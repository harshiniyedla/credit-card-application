package com.royalfinance.service;

import com.royalfinance.dto.CreditScoreResponse;
import com.royalfinance.entity.CreditScore;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.exception.NotFoundException;
import com.royalfinance.repository.CreditScoreRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Returns the saved score, or calculates and saves one. */
@Service
public class CreditScoreService {

	private final CreditScoreRepository scores;
	private final ScoreCalculator calculator;
	private final ApplicationEventPublisher events;

	public CreditScoreService(CreditScoreRepository scores, ScoreCalculator calculator,
			ApplicationEventPublisher events) {
		this.scores = scores;
		this.calculator = calculator;
		this.events = events;
	}

	/** The problem statement: "return an existing score if one is available", otherwise calculate it. */
	@Transactional
	public CreditScore findOrCalculate(Long userId, Applicant applicant) {
		return scores.findByUserId(userId).orElseGet(() -> calculate(userId, applicant));
	}

	@Transactional(readOnly = true)
	public CreditScoreResponse getScore(Long userId) {
		return scores.findByUserId(userId)
				.map(saved -> new CreditScoreResponse(saved.getScore(), saved.getReason(), saved.getCreatedAt()))
				.orElseThrow(() -> new NotFoundException("Your score is calculated after your first application"));
	}

	private CreditScore calculate(Long userId, Applicant applicant) {
		ScoringRule rule = calculator.calculate(applicant);
		CreditScore saved = scores.save(new CreditScore(userId, rule.score(), rule.reason()));
		events.publishEvent(AuditEvent.success(null, AuditAction.CREDIT_SCORE_CALCULATED, "CREDIT_SCORE", saved.getId()));
		return saved;
	}
}
