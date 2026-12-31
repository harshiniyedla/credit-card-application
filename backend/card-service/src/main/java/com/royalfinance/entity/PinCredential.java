package com.royalfinance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;

/** The PIN of one card, and the lock that stops guessing. */
@Entity
@Table(name = "pin_credentials")
public class PinCredential extends BaseEntity {

	public static final int MAX_ATTEMPTS = 3;
	private static final Duration LOCK_TIME = Duration.ofMinutes(15);

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "card_id", nullable = false, updatable = false)
	private Card card;

	@Column(name = "pin_hash", nullable = false, length = 100)
	private String pinHash;

	@Column(name = "pending_pin_enc")
	private String pendingPinEnc;

	@Column(name = "failed_attempts", nullable = false)
	private int failedAttempts;

	@Column(name = "locked_until")
	private Instant lockedUntil;

	@Column(name = "changed_at")
	private Instant changedAt;

	protected PinCredential() {
	}

	public PinCredential(Card card, String pinHash, String encryptedUntilSeen) {
		this.card = card;
		this.pinHash = pinHash;
		this.pendingPinEnc = encryptedUntilSeen;
	}

	/** After the customer has seen the first-time PIN, nobody can read it again. */
	public void forgetFirstPin() {
		this.pendingPinEnc = null;
	}

	public void changeTo(String newPinHash) {
		this.pinHash = newPinHash;
		this.pendingPinEnc = null;
		this.failedAttempts = 0;
		this.lockedUntil = null;
		this.changedAt = Instant.now();
	}

	/** Counts a wrong try. The third one locks the PIN. */
	public void recordFailure() {
		failedAttempts++;
		if (failedAttempts >= MAX_ATTEMPTS) {
			lockedUntil = Instant.now().plus(LOCK_TIME);
			failedAttempts = 0;
		}
	}

	public boolean isLocked() {
		return lockedUntil != null && Instant.now().isBefore(lockedUntil);
	}

	public Card getCard() {
		return card;
	}

	public String getPinHash() {
		return pinHash;
	}

	public String getPendingPinEnc() {
		return pendingPinEnc;
	}

	public int getAttemptsLeft() {
		return MAX_ATTEMPTS - failedAttempts;
	}

	public Instant getLockedUntil() {
		return lockedUntil;
	}
}
