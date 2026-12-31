package com.royalfinance;

import static com.royalfinance.ServiceClient.json;
import static com.royalfinance.ServiceClient.newCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.royalfinance.enums.CardType;
import com.royalfinance.message.ApplicationApproved;
import com.royalfinance.message.Topics;
import com.royalfinance.security.FingerprintService;
import com.royalfinance.service.CardService;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** From the Kafka message "approved" to a card with the customer's own PIN. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(EmbeddedDatabaseConfig.class)
@EmbeddedKafka(partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class CardFlowTest {

	private static final String CARD = "/api/v1/cards/me";
	private static final String SETUP = CARD + "/pin/setup";
	private static final String CHANGE = CARD + "/pin/change";
	private static final JsonMapper JSON = JsonMapper.builder().build();

	@LocalServerPort
	private int port;
	@Autowired
	private KafkaTemplate<String, Object> kafka;
	@Autowired
	private CardService cardService;
	@Autowired
	private FingerprintService fingerprints;
	@Autowired
	private JdbcTemplate jdbc;

	private ServiceClient maya;
	private Long mayaId;

	@BeforeEach
	void logIn() {
		maya = newCustomer(port);
		mayaId = Long.valueOf(maya.userId());
	}

	@Test
	@DisplayName("A Kafka message creates one masked card, even if it arrives twice")
	void createsCardFromMessage() {
		assertThat(maya.get(CARD).statusCode()).isEqualTo(404);
		kafka.send(Topics.APPLICATION_APPROVED, "1", approved());
		kafka.send(Topics.APPLICATION_APPROVED, "1", approved());
		await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertThat(maya.get(CARD).statusCode()).isEqualTo(200));

		JsonNode card = json(maya.get(CARD));
		assertThat(card.get("maskedNumber").asString()).matches("\\*{4} \\*{4} \\*{4} [0-9]{4}");
		assertThat(card.get("cardType").asString()).isEqualTo("GOLD");
		assertThat(card.get("creditLimit").decimalValue()).isEqualByComparingTo("20000");
		assertThat(card.get("status").asString()).isEqualTo("PENDING_PIN");
		cardService.createCard(approved());
		assertThat(jdbc.queryForObject("SELECT count(*) FROM cards WHERE user_id = ?", Integer.class, mayaId)).isEqualTo(1);
	}

	@Test
	@DisplayName("The number and first-time PIN are shown once, even with five clicks, and then erased")
	void showsDetailsOnce() {
		cardService.createCard(approved());
		List<CompletableFuture<HttpResponse<String>>> clicks = Stream.generate(() -> CompletableFuture
				.supplyAsync(() -> maya.post(CARD + "/details", ""))).limit(5).toList();
		List<HttpResponse<String>> answers = clicks.stream().map(CompletableFuture::join).toList();

		assertThat(answers.stream().map(HttpResponse::statusCode).sorted().toList()).containsExactly(200, 409, 409, 409, 409);
		HttpResponse<String> shown = answers.stream().filter(answer -> answer.statusCode() == 200).findFirst().orElseThrow();
		assertThat(shown.headers().firstValue("Cache-Control")).hasValue("no-store");
		assertThat(json(maya.get(CARD)).get("detailsAvailable").asBoolean()).isFalse();

		String saved = savedRows();
		assertThat(saved).contains("pending_number_enc=null", "pending_pin_enc=null")
				.doesNotContain(json(shown).get("cardNumber").asString());
	}

	@Test
	@DisplayName("With the right details the customer sets a PIN, the card is active, and history is saved")
	void setsUpPin() {
		HttpResponse<String> response = maya.post(SETUP, setupForm().toString());

		assertThat(response.statusCode()).isEqualTo(204);
		assertThat(json(maya.get(CARD)).get("status").asString()).isEqualTo("ACTIVE");
		assertThat(savedRows()).contains("pin_hash=$2").doesNotContain("2580");
		assertThat(jdbc.queryForList("SELECT action FROM audit_logs WHERE actor_user_id = ? ORDER BY id", String.class, mayaId))
				.containsExactly("CARD_DETAILS_VIEWED", "PIN_SET_UP");
		assertThat(json(maya.post(SETUP, change("2580", "1357").put("firstTimePin", "2580")
				.put("cardNumber", "9999000000000000").put("documentNumber", "X1234567").toString()))
				.get("code").asString()).isEqualTo("PIN_ALREADY_SET");
	}

	@ParameterizedTest(name = "wrong {0}")
	@CsvSource({"cardNumber, 9999000000000000", "firstTimePin, 0000", "documentNumber, WRONG123"})
	@DisplayName("One wrong detail is refused without saying which one")
	void refusesWrongDetail(String field, String value) {
		HttpResponse<String> response = maya.post(SETUP, setupForm().put(field, value).toString());

		assertThat(response.statusCode()).isEqualTo(400);
		assertThat(json(response).get("code").asString()).isEqualTo("DETAILS_DO_NOT_MATCH");
		assertThat(json(response).get("message").asString()).isEqualTo("The details do not match. Tries left: 2");
		assertThat(json(maya.get(CARD)).get("status").asString()).isEqualTo("PENDING_PIN");
	}

	@ParameterizedTest(name = "{0} = {1}")
	@CsvSource({"newPin, 1234", "newPin, 7777", "newPin, 12", "confirmPin, 9753", "cardNumber, 123", "documentNumber, ''"})
	@DisplayName("A mistake in one field names that field and does not use up a try")
	void namesBadField(String field, String value) {
		ObjectNode form = setupForm().put(field, value);
		if (field.equals("newPin")) {
			form.put("confirmPin", value);
		}
		HttpResponse<String> response = maya.post(SETUP, form.toString());

		assertThat(response.statusCode()).isEqualTo(400);
		assertThat(json(response).get("fieldErrors").propertyNames()).containsExactly(field);
		assertThat(failedAttempts()).isZero();
	}

	@Test
	@DisplayName("Ten guesses at the same moment still give only three tries, and the lock lasts 15 minutes")
	void locksUnderAttack() {
		maya.post(SETUP, setupForm().toString());
		String guess = change("9753", "1357").toString();
		List<CompletableFuture<Integer>> guesses = Stream.generate(() -> CompletableFuture
				.supplyAsync(() -> maya.post(CHANGE, guess).statusCode())).limit(10).toList();
		List<Integer> answers = guesses.stream().map(CompletableFuture::join).sorted().toList();

		assertThat(answers).containsExactly(400, 400, 423, 423, 423, 423, 423, 423, 423, 423);
		String right = change("2580", "1357").toString();
		assertThat(maya.post(CHANGE, right).statusCode()).as("right PIN while locked").isEqualTo(423);

		jdbc.update("UPDATE pin_credentials SET locked_until = now() - interval '1 second' WHERE card_id = "
				+ "(SELECT id FROM cards WHERE user_id = ?)", mayaId);
		assertThat(maya.post(CHANGE, right).statusCode()).as("after the lock ends").isEqualTo(204);
	}

	@Test
	@DisplayName("Another customer sees nothing, and requests that skip the gateway are refused")
	void protectsCard() {
		cardService.createCard(approved());
		assertThat(newCustomer(port).post(CARD + "/details", "").statusCode()).isEqualTo(404);
		assertThat(new ServiceClient(port, maya.userId(), "wrong-secret").post(CARD + "/details", "").statusCode()).isEqualTo(403);
		assertThat(json(maya.get(CARD)).get("detailsAvailable").asBoolean()).isTrue();
	}

	private ApplicationApproved approved() {
		return new ApplicationApproved(mayaId, mayaId, CardType.GOLD, BigDecimal.valueOf(20_000),
				fingerprints.ofDocument(mayaId, "X1234567"));
	}

	/** Creates the card, reads its details once and fills in the form correctly. The new PIN is 2580. */
	private ObjectNode setupForm() {
		cardService.createCard(approved());
		JsonNode details = json(maya.post(CARD + "/details", ""));
		String firstPin = details.get("firstTimePin").asString();
		String newPin = firstPin.equals("2580") ? "2581" : "2580";
		return JSON.createObjectNode().put("cardNumber", details.get("cardNumber").asString())
				.put("firstTimePin", firstPin).put("documentNumber", "x12-345 67")
				.put("newPin", newPin).put("confirmPin", newPin);
	}

	private static ObjectNode change(String current, String next) {
		return JSON.createObjectNode().put("currentPin", current).put("newPin", next).put("confirmPin", next);
	}

	private int failedAttempts() {
		return jdbc.queryForObject("SELECT failed_attempts FROM pin_credentials p JOIN cards c ON c.id = p.card_id "
				+ "WHERE c.user_id = ?", Integer.class, mayaId);
	}

	private String savedRows() {
		Map<String, Object> row = jdbc.queryForMap("SELECT pending_number_enc, card_number_hash, card_last4, pin_hash, "
				+ "pending_pin_enc FROM cards c JOIN pin_credentials p ON p.card_id = c.id WHERE user_id = ?", mayaId);
		return row.toString();
	}
}
