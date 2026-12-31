package com.royalfinance.messaging;

import com.royalfinance.enums.ApplicationStatus;
import com.royalfinance.message.ApplicationSubmitted;
import com.royalfinance.message.Topics;
import com.royalfinance.repository.ApplicationRepository;
import com.royalfinance.service.ApplicationService;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Tells the credit rating service, through Kafka, that a customer has applied. */
@Component
public class ApplicationPublisher {

	private static final Logger log = LoggerFactory.getLogger(ApplicationPublisher.class);

	private final KafkaTemplate<String, Object> kafka;
	private final ApplicationRepository applications;
	private final Duration resendAfter;

	public ApplicationPublisher(KafkaTemplate<String, Object> kafka, ApplicationRepository applications,
			@Value("${app.resend-after}") Duration resendAfter) {
		this.kafka = kafka;
		this.applications = applications;
		this.resendAfter = resendAfter;
	}

	/** AFTER_COMMIT: first the application is safely saved, then the message is sent. */
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void send(ApplicationSubmitted message) {
		try {
			kafka.send(Topics.APPLICATION_SUBMITTED, message.applicationId().toString(), message);
		} catch (KafkaException ex) {
			log.warn("Kafka is not available. Application {} will be sent again later", message.applicationId());
		}
	}

	/** If Kafka or the rating service was down, applications still wait for a score. Send them again. */
	@Scheduled(fixedDelayString = "${app.resend-after}")
	@Transactional(readOnly = true)
	public void resendWaiting() {
		applications.findTop100ByStatusAndSubmittedAtBefore(ApplicationStatus.SUBMITTED, Instant.now().minus(resendAfter))
				.stream().map(ApplicationService::submittedMessage).forEach(this::send);
	}
}
