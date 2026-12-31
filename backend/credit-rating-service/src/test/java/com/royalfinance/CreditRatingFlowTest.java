package com.royalfinance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.royalfinance.message.ApplicationSubmitted;
import com.royalfinance.message.CreditScoreCalculated;
import com.royalfinance.message.Topics;
import com.royalfinance.security.InternalHeaders;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.apache.kafka.clients.consumer.Consumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Sends an application through a real Kafka and reads the score that comes back. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabaseConfig.class)
@EmbeddedKafka(partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class CreditRatingFlowTest {

	@Autowired
	private KafkaTemplate<String, Object> kafka;
	@Autowired
	private ConsumerFactory<String, Object> consumers;
	@Autowired
	private MockMvc mvc;

	private Consumer<String, Object> reader;

	@BeforeEach
	void openMailbox() {
		reader = consumers.createConsumer("test-reader", "");
		reader.subscribe(List.of(Topics.CREDIT_SCORE_CALCULATED));
	}

	@AfterEach
	void closeMailbox() {
		reader.close();
	}

	@Test
	@DisplayName("The first application gets a new score, and later ones get the same saved score")
	void calculatesThenReuses() throws Exception {
		assertThat(rate(1L, 77L, 240_000).score()).isEqualTo(500);
		// The salary is now low, but a score exists, so the problem statement says to return it.
		assertThat(rate(2L, 77L, 10_000).score()).isEqualTo(500);

		mvc.perform(get("/api/v1/credit-score").header(InternalHeaders.USER_ID, 77)
						.header(InternalHeaders.SECRET, TestSecrets.INTERNAL_SECRET))
				.andExpect(status().isOk()).andExpect(jsonPath("$.score", is(500)));
	}

	@Test
	@DisplayName("A broken message is skipped, and the next one still works")
	void survivesBrokenMessage() {
		kafka.send(Topics.APPLICATION_SUBMITTED, "bad", "not an application");
		assertThat(rate(3L, 78L, 60_000).score()).isEqualTo(150);
	}

	@Test
	@DisplayName("No score yet gives 404, and a request that skips the gateway gives 403")
	void refusesWrongRequests() throws Exception {
		mvc.perform(get("/api/v1/credit-score").header(InternalHeaders.USER_ID, 12345)
				.header(InternalHeaders.SECRET, TestSecrets.INTERNAL_SECRET)).andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/credit-score").header(InternalHeaders.USER_ID, 77)).andExpect(status().isForbidden());
	}

	private CreditScoreCalculated rate(long applicationId, long userId, long salary) {
		kafka.send(Topics.APPLICATION_SUBMITTED, String.valueOf(applicationId),
				new ApplicationSubmitted(applicationId, userId, BigDecimal.valueOf(salary), 0));
		var answer = KafkaTestUtils.getSingleRecord(reader, Topics.CREDIT_SCORE_CALCULATED, Duration.ofSeconds(20));
		reader.commitSync();
		CreditScoreCalculated score = (CreditScoreCalculated) answer.value();
		assertThat(score.applicationId()).isEqualTo(applicationId);
		return score;
	}
}
