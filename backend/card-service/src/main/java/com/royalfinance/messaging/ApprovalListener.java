package com.royalfinance.messaging;

import com.royalfinance.message.ApplicationApproved;
import com.royalfinance.message.Topics;
import com.royalfinance.service.CardService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Waits for approved applications, then creates the card. */
@Component
public class ApprovalListener {

	private final CardService cardService;

	public ApprovalListener(CardService cardService) {
		this.cardService = cardService;
	}

	@KafkaListener(topics = Topics.APPLICATION_APPROVED)
	public void onApproval(ApplicationApproved message) {
		cardService.createCard(message);
	}
}
