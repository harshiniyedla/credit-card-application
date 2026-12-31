package com.royalfinance;

import static com.royalfinance.ServiceClient.json;
import static com.royalfinance.ServiceClient.newCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.royalfinance.entity.Application;
import com.royalfinance.message.ApplicationApproved;
import com.royalfinance.message.ApplicationSubmitted;
import com.royalfinance.message.CreditScoreCalculated;
import com.royalfinance.message.Topics;
import com.royalfinance.messaging.ApplicationPublisher;
import com.royalfinance.messaging.ApprovalPublisher;
import com.royalfinance.repository.ApplicationRepository;
import com.royalfinance.security.EncryptionService;
import com.royalfinance.security.FingerprintService;
import com.royalfinance.service.ApplicationService;
import com.royalfinance.service.DecisionService;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.apache.kafka.clients.consumer.Consumer;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Submits and reads applications over real HTTP, like the React form will. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(EmbeddedDatabaseConfig.class)
@EmbeddedKafka(partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class ApplicationFlowTest {

	private static final String APPLICATIONS = "/api/v1/applications";
	private static final String PROFILE = "/api/v1/customers/me";
	private static final JsonMapper JSON = JsonMapper.builder().build();

	@LocalServerPort
	private int port;
	@Autowired
	private ApplicationRepository applications;
	@Autowired
	private EncryptionService encryption;
	@Autowired
	private JdbcTemplate jdbc;

	private ServiceClient maya;

	@Autowired
	private KafkaTemplate<String, Object> kafka;
	@Autowired
	private ConsumerFactory<String, Object> consumers;
	@Autowired
	private DecisionService decisionService;
	@Autowired
	private ApplicationPublisher publisher;
	@Autowired
	private ApprovalPublisher approvalPublisher;
	@Autowired
	private FingerprintService fingerprints;

	private Consumer<String, Object> reader;

	@BeforeEach
	void openMailbox() {
		reader = consumers.createConsumer("test-" + UUID.randomUUID(), "");
		reader.subscribe(List.of(Topics.APPLICATION_SUBMITTED, Topics.APPLICATION_APPROVED));
	}

	@AfterEach
	void closeMailbox() {
		reader.close();
	}

	@BeforeEach
	void logIn() {
		maya = newCustomer(port);
	}

	@Test
	@DisplayName("Submitting saves the application and the profile, and shows only the last four characters")
	void submits() {
		HttpResponse<String> response = maya.post(APPLICATIONS, form().toString());

		assertThat(response.statusCode()).isEqualTo(201);
		assertThat(json(response).get("status").asString()).isEqualTo("SUBMITTED");
		assertThat(json(response).get("referenceNo").asString()).matches("RF-\\d+");
		assertThat(json(response).get("annualSalary").decimalValue()).isEqualByComparingTo("240000");
		assertThat(json(response).get("currency").asString()).isEqualTo("USD");
		assertThat(json(response).get("documentLast4").asString()).isEqualTo("4567");
		assertThat(response.body()).doesNotContain("X1234567");
		assertThat(json(maya.get(PROFILE)).get("fullName").asString()).isEqualTo("Maya Iyer");
	}

	@Test
	@DisplayName("The document number is encrypted in the database and can be read with the key")
	void encryptsDocument() {
		long id = json(maya.post(APPLICATIONS, form().put("documentNumber", "x12-345 67").toString())).get("id").asLong();
		Application saved = applications.findById(id).orElseThrow();

		assertThat(saved.getDocumentNumberEnc()).doesNotContain("X1234567");
		assertThat(encryption.decrypt(saved.getDocumentNumberEnc(), ApplicationService.DOCUMENT_PURPOSE))
				.isEqualTo("X1234567");
	}

	@ParameterizedTest(name = "{0} = {1}")
	@CsvSource({
			"fullName, ''",
			"phone, 12345",
			"dateOfBirth, 2020-01-01",
			"address, ' '",
			"employerName, ''",
			"annualSalary, -1",
			"annualSalary, 1000000000",
			"annualSalary, 10.999",
			"existingCardCount, -1",
			"documentNumber, AB1",
			"documentNumber, X123<b>4567"})
	@DisplayName("A mistake in one field names that field")
	void refusesBadField(String field, String value) {
		HttpResponse<String> response = maya.post(APPLICATIONS, form().put(field, value).toString());

		assertThat(response.statusCode()).isEqualTo(400);
		assertThat(json(response).get("fieldErrors").propertyNames()).containsExactly(field);
		assertThat(maya.get(PROFILE).statusCode()).as("nothing was saved").isEqualTo(404);
	}

	@Test
	@DisplayName("An empty form lists every required field at once")
	void listsAllMissingFields() {
		HttpResponse<String> response = maya.post(APPLICATIONS, "{}");

		assertThat(json(response).get("fieldErrors").propertyNames()).containsExactlyInAnyOrder("fullName", "phone",
				"dateOfBirth", "address", "employmentType", "annualSalary", "existingCardCount", "documentType",
				"documentNumber");
	}

	@Test
	@DisplayName("An unknown choice is refused, and a retired person needs no employer")
	void checksEmploymentType() {
		assertThat(maya.post(APPLICATIONS, form().put("employmentType", "PIRATE").toString()).statusCode()).isEqualTo(400);

		HttpResponse<String> retired = maya.post(APPLICATIONS, form().put("employmentType", "RETIRED").toString());
		assertThat(retired.statusCode()).isEqualTo(201);
		assertThat(json(retired).get("employerName").isNull()).isTrue();
	}

	@Test
	@DisplayName("A second application is refused while the first is open")
	void refusesSecond() {
		maya.post(APPLICATIONS, form().toString());
		HttpResponse<String> second = maya.post(APPLICATIONS, form().toString());

		assertThat(second.statusCode()).isEqualTo(409);
		assertThat(json(second).get("code").asString()).isEqualTo("APPLICATION_ALREADY_EXISTS");
	}

	@Test
	@DisplayName("Five clicks at the same moment create one application")
	void survivesDoubleClick() {
		String body = form().toString();
		List<CompletableFuture<Integer>> clicks = Stream.generate(() -> CompletableFuture
				.supplyAsync(() -> maya.post(APPLICATIONS, body).statusCode())).limit(5).toList();
		List<Integer> answers = clicks.stream().map(CompletableFuture::join).sorted().toList();

		assertThat(answers).containsExactly(201, 409, 409, 409, 409);
		assertThat(json(maya.get(APPLICATIONS)).get("totalItems").asInt()).isEqualTo(1);
	}

	@Test
	@DisplayName("After documents were requested, the customer may apply again, newest first")
	void allowsNewAfterDocuments() {
		long first = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();
		jdbc.update("UPDATE applications SET status = 'DOCUMENTS_REQUIRED' WHERE id = ?", first);
		long second = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();

		var list = json(maya.get(APPLICATIONS + "?page=0&size=1"));
		assertThat(list.get("totalItems").asInt()).isEqualTo(2);
		assertThat(list.get("items").get(0).get("id").asLong()).isEqualTo(second);
		assertThat(maya.get(APPLICATIONS + "?size=1000").statusCode()).isEqualTo(400);
	}

	@Test
	@DisplayName("Another customer cannot see my application, not even that it exists")
	void hidesFromOthers() {
		long id = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();
		ServiceClient other = newCustomer(port);
		HttpResponse<String> notMine = other.get(APPLICATIONS + "/" + id);
		HttpResponse<String> missing = other.get(APPLICATIONS + "/999999999");

		assertThat(maya.get(APPLICATIONS + "/" + id).statusCode()).isEqualTo(200);
		assertThat(notMine.statusCode()).isEqualTo(404);
		assertThat(json(notMine).get("message")).isEqualTo(json(missing).get("message"));
		assertThat(json(other.get(APPLICATIONS)).get("totalItems").asInt()).isZero();
	}

	@Test
	@DisplayName("A phone number can belong to only one customer")
	void refusesUsedPhone() {
		ObjectNode form = form();
		maya.post(APPLICATIONS, form.toString());
		HttpResponse<String> response = newCustomer(port).post(APPLICATIONS, form.toString());

		assertThat(response.statusCode()).isEqualTo(409);
		assertThat(json(response).get("code").asString()).isEqualTo("PHONE_ALREADY_USED");
	}

	@Test
	@DisplayName("The profile page changes phone and address, but not name or date of birth")
	void updatesContact() {
		maya.post(APPLICATIONS, form().toString());
		String phone = randomPhone();
		HttpResponse<String> response = maya.put(PROFILE, JSON.createObjectNode().put("phone", phone)
				.put("address", "9 New Road").put("fullName", "Someone Else").toString());

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(json(response).get("phone").asString()).isEqualTo(phone);
		assertThat(json(response).get("address").asString()).isEqualTo("9 New Road");
		assertThat(json(maya.get(PROFILE)).get("fullName").asString()).isEqualTo("Maya Iyer");
	}

	@Test
	@DisplayName("Requests that skip the gateway are refused, even with a user ID")
	void refusesDirectRequests() {
		ServiceClient stranger = new ServiceClient(port, maya.userId(), "wrong-secret");

		assertThat(stranger.get(PROFILE).statusCode()).isEqualTo(403);
		assertThat(json(stranger.post(APPLICATIONS, form().toString())).get("code").asString()).isEqualTo("GATEWAY_ONLY");
	}

	@ParameterizedTest(name = "score {0} gives {1} {2} {3}")
	@CsvSource({"500, APPROVED, PLATINUM, 40000", "300, APPROVED, GOLD, 20000", "150, APPROVED, VISA, 10000",
			"50, DOCUMENTS_REQUIRED, , "})
	@DisplayName("Submitting sends a Kafka message, and the score that comes back decides the application")
	void decidesFromScore(int score, String status, String card, BigDecimal limit) {
		long id = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();

		ApplicationSubmitted sent = read(ApplicationSubmitted.class, message -> message.applicationId() == id);
		assertThat(sent.userId()).hasToString(maya.userId());
		assertThat(sent.annualSalaryUsd()).isEqualByComparingTo("240000");

		CreditScoreCalculated answer = new CreditScoreCalculated(id, sent.userId(), score, "Test reason");
		kafka.send(Topics.CREDIT_SCORE_CALCULATED, String.valueOf(id), answer);
		await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
				assertThat(json(maya.get(APPLICATIONS + "/" + id)).get("status").asString()).isEqualTo(status));

		var decided = json(maya.get(APPLICATIONS + "/" + id));
		assertThat(decided.get("creditScore").asInt()).isEqualTo(score);
		assertThat(decided.get("cardType").asString(null)).isEqualTo(card);
		if (limit != null) {
			assertThat(decided.get("creditLimit").decimalValue()).isEqualByComparingTo(limit);
		}
	}

	@Test
	@DisplayName("A repeated or late message does not change a decision")
	void ignoresRepeatedMessage() {
		long id = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();
		decisionService.decide(id, 500, "First");
		decisionService.decide(id, 50, "Second");
		decisionService.decide(999_999_999L, 500, "Unknown application");

		assertThat(json(maya.get(APPLICATIONS + "/" + id)).get("decisionReason").asString()).isEqualTo("First");
	}

	@Test
	@DisplayName("An application still waiting for a score is sent to Kafka again")
	void sendsWaitingAgain() {
		long id = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();
		read(ApplicationSubmitted.class, message -> message.applicationId() == id);
		jdbc.update("UPDATE applications SET submitted_at = now() - interval '5 minutes' WHERE id = ?", id);
		publisher.resendWaiting();

		read(ApplicationSubmitted.class, message -> message.applicationId() == id);
	}

	@Test
	@DisplayName("An approval asks for a card without sending the document number, and is sent again if it was lost")
	void asksForCard() {
		long id = json(maya.post(APPLICATIONS, form().toString())).get("id").asLong();
		decisionService.decide(id, 300, "Test");
		ApplicationApproved sent = read(ApplicationApproved.class, message -> message.applicationId() == id);

		assertThat(sent.creditLimitUsd()).isEqualByComparingTo("20000");
		assertThat(sent.documentFingerprint())
				.isEqualTo(fingerprints.ofDocument(Long.valueOf(maya.userId()), "X1234567")).doesNotContain("X1234567");

		jdbc.update("UPDATE applications SET card_requested_at = NULL, decided_at = now() - interval '5 minutes' "
				+ "WHERE id = ?", id);
		approvalPublisher.sendMissing();
		read(ApplicationApproved.class, message -> message.applicationId() == id);
		assertThat(jdbc.queryForObject("SELECT card_requested_at IS NOT NULL FROM applications WHERE id = ?",
				Boolean.class, id)).isTrue();
	}

	/** Reads Kafka until the wanted message arrives. */
	private <T> T read(Class<T> type, Predicate<T> wanted) {
		long giveUp = System.nanoTime() + Duration.ofSeconds(15).toNanos();
		while (System.nanoTime() < giveUp) {
			for (var message : reader.poll(Duration.ofMillis(200))) {
				if (type.isInstance(message.value()) && wanted.test(type.cast(message.value()))) {
					return type.cast(message.value());
				}
			}
		}
		throw new AssertionError("No " + type.getSimpleName() + " message");
	}

	private static ObjectNode form() {
		return JSON.createObjectNode().put("fullName", "Maya Iyer").put("phone", randomPhone())
				.put("dateOfBirth", "1994-05-12").put("address", "12 Sample Street")
				.put("employmentType", "SALARIED").put("employerName", "Example Corp")
				.put("annualSalary", 240000).put("existingCardCount", 0)
				.put("documentType", "PASSPORT").put("documentNumber", "X1234567");
	}

	private static String randomPhone() {
		return "+1" + ThreadLocalRandom.current().nextLong(2_000_000_000L, 9_999_999_999L);
	}
}
