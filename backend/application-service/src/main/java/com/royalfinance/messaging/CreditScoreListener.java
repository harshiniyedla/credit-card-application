package com.royalfinance.messaging;

import com.royalfinance.message.CreditScoreCalculated;
import com.royalfinance.message.Topics;
import com.royalfinance.service.DecisionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Waits for scores from the credit rating service. */
@Component
public class CreditScoreListener {

	private final DecisionService decisionService;

	public CreditScoreListener(DecisionService decisionService) {
		this.decisionService = decisionService;
	}

	@KafkaListener(topics = Topics.CREDIT_SCORE_CALCULATED)
	public void onScore(CreditScoreCalculated message) {
		decisionService.decide(message.applicationId(), message.score(), message.reason());
	}
}
