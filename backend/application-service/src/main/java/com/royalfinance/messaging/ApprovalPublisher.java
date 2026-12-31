package com.royalfinance.messaging;

import com.royalfinance.entity.Application;
import com.royalfinance.enums.ApplicationStatus;
import com.royalfinance.message.ApplicationApproved;
import com.royalfinance.message.Topics;
import com.royalfinance.repository.ApplicationRepository;
import com.royalfinance.security.EncryptionService;
import com.royalfinance.security.FingerprintService;
import com.royalfinance.service.ApplicationService;
import com.royalfinance.service.ApprovalDecided;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Asks card-service, through Kafka, to create a card for an approved application. */
@Component
public class ApprovalPublisher {

	private static final Logger log = LoggerFactory.getLogger(ApprovalPublisher.class);

	private final KafkaTemplate<String, Object> kafka;
	private final ApplicationRepository applications;
	private final EncryptionService encryption;
	private final FingerprintService fingerprints;
	private final Duration resendAfter;

	public ApprovalPublisher(KafkaTemplate<String, Object> kafka, ApplicationRepository applications,
			EncryptionService encryption, FingerprintService fingerprints,
			@Value("${app.resend-after}") Duration resendAfter) {
		this.kafka = kafka;
		this.applications = applications;
		this.encryption = encryption;
		this.fingerprints = fingerprints;
		this.resendAfter = resendAfter;
	}

	/** First the decision is safely saved, then the message is sent (in a new transaction). */
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void onApproval(ApprovalDecided event) {
		applications.findById(event.applicationId()).ifPresent(this::send);
	}

	/** If Kafka was down, the message is still missing. Try again. */
	@Scheduled(fixedDelayString = "${app.resend-after}")
	@Transactional
	public void sendMissing() {
		applications.findTop100ByStatusAndCardRequestedAtIsNullAndDecidedAtBefore(ApplicationStatus.APPROVED,
				Instant.now().minus(resendAfter)).forEach(this::send);
	}

	private void send(Application application) {
		try {
			// join() waits until Kafka has the message. Only then do we remember that it was sent.
			kafka.send(Topics.APPLICATION_APPROVED, application.getId().toString(), message(application)).join();
			application.markCardRequested();
		} catch (KafkaException | CompletionException ex) {
			log.warn("Kafka is not available. The card for application {} will be requested again later",
					application.getId());
		}
	}

	private ApplicationApproved message(Application application) {
		Long userId = application.getCustomer().getUserId();
		String document = encryption.decrypt(application.getDocumentNumberEnc(), ApplicationService.DOCUMENT_PURPOSE);
		return new ApplicationApproved(application.getId(), userId, application.getCardType(),
				application.getCreditLimitUsd(), fingerprints.ofDocument(userId, document));
	}
}
