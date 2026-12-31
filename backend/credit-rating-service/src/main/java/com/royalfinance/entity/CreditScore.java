package com.royalfinance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** The saved score of one customer. */
@Entity
@Table(name = "credit_scores")
public class CreditScore extends BaseEntity {

	@Column(name = "user_id", nullable = false, updatable = false)
	private Long userId;

	@Column(nullable = false)
	private int score;

	@Column(nullable = false, length = 300)
	private String reason;

	protected CreditScore() {
	}

	public CreditScore(Long userId, int score, String reason) {
		this.userId = userId;
		this.score = score;
		this.reason = reason;
	}

	public Long getUserId() {
		return userId;
	}

	public int getScore() {
		return score;
	}

	public String getReason() {
		return reason;
	}
}
