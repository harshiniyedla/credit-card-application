package com.royalfinance.messaging;

import com.royalfinance.entity.CreditScore;
import com.royalfinance.message.ApplicationSubmitted;
import com.royalfinance.message.CreditScoreCalculated;
import com.royalfinance.message.Topics;
import com.royalfinance.service.Applicant;
import com.royalfinance.service.CreditScoreService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Waits for new applications, then answers with a score. */
@Component
public class ApplicationListener {

	private final CreditScoreService creditScoreService;
	private final KafkaTemplate<String, Object> kafka;

	public ApplicationListener(CreditScoreService creditScoreService, KafkaTemplate<String, Object> kafka) {
		this.creditScoreService = creditScoreService;
		this.kafka = kafka;
	}

	@KafkaListener(topics = Topics.APPLICATION_SUBMITTED)
	public void onApplication(ApplicationSubmitted message) {
		CreditScore score = creditScoreService.findOrCalculate(message.userId(),
				new Applicant(message.annualSalaryUsd(), message.existingCardCount()));

		// join() waits until Kafka has the answer. If that fails, Kafka gives us the application again.
		kafka.send(Topics.CREDIT_SCORE_CALCULATED, message.applicationId().toString(),
				new CreditScoreCalculated(message.applicationId(), message.userId(), score.getScore(), score.getReason()))
				.join();
	}
}
