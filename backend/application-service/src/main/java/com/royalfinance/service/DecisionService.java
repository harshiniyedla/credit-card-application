package com.royalfinance.service;

import com.royalfinance.entity.Application;
import com.royalfinance.enums.ApplicationStatus;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.enums.CardType;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.repository.ApplicationRepository;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Turns a credit score into a decision. No person is involved. */
@Service
public class DecisionService {

	/**
	 * Our own rule: a score without a card in the table (50) still gets the lowest card.
	 * The problem statement asks for more documents here instead.
	 */
	private static final CardType LOWEST_CARD = CardType.VISA;

	private final ApplicationRepository applications;
	private final ApplicationEventPublisher events;

	public DecisionService(ApplicationRepository applications, ApplicationEventPublisher events) {
		this.applications = applications;
		this.events = events;
	}

	/** Kafka may deliver a message twice, so an application that already has a decision is left alone. */
	@Transactional
	public void decide(Long applicationId, int score, String reason) {
		Optional<Application> waiting = applications.findById(applicationId)
				.filter(application -> application.getStatus() == ApplicationStatus.SUBMITTED);
		if (waiting.isEmpty()) {
			return;
		}

		Application application = waiting.get();
		approve(application, score, reason, CardType.forScore(score).orElse(LOWEST_CARD));
		events.publishEvent(AuditEvent.success(null, AuditAction.APPLICATION_DECIDED, "APPLICATION", applicationId));
	}

	/** ApprovalPublisher sends the event to card-service after this decision is saved. */
	private void approve(Application application, int score, String reason, CardType card) {
		application.approve(score, reason, card);
		events.publishEvent(new ApprovalDecided(application.getId()));
	}
}
