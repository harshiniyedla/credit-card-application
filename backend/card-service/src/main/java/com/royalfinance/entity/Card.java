package com.royalfinance.entity;

import com.royalfinance.enums.CardStatus;
import com.royalfinance.enums.CardType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A customer's card. Built by CardFactory. */
@Entity
@Table(name = "cards")
public class Card extends BaseEntity {

	@Column(name = "application_id", nullable = false, updatable = false)
	private Long applicationId;

	@Column(name = "user_id", nullable = false, updatable = false)
	private Long userId;

	@Column(name = "card_number_hash", nullable = false, updatable = false, length = 64)
	private String cardNumberHash;

	@Column(name = "card_last4", nullable = false, updatable = false, length = 4)
	private String cardLast4;

	@Column(name = "pending_number_enc")
	private String pendingNumberEnc;

	@Column(name = "document_fingerprint", nullable = false, updatable = false, length = 64)
	private String documentFingerprint;

	@Enumerated(EnumType.STRING)
	@Column(name = "card_type", nullable = false, length = 20)
	private CardType cardType;

	@Column(name = "credit_limit_usd", nullable = false, precision = 14, scale = 2)
	private BigDecimal creditLimitUsd;

	@Column(name = "expiry_date", nullable = false)
	private LocalDate expiryDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CardStatus status = CardStatus.PENDING_PIN;

	protected Card() {
	}

	public Card(Long applicationId, Long userId, CardType cardType, BigDecimal creditLimitUsd, LocalDate expiryDate,
			String documentFingerprint) {
		this.applicationId = applicationId;
		this.userId = userId;
		this.cardType = cardType;
		this.creditLimitUsd = creditLimitUsd;
		this.expiryDate = expiryDate;
		this.documentFingerprint = documentFingerprint;
	}

	public void setNumber(String hash, String last4, String encryptedUntilSeen) {
		this.cardNumberHash = hash;
		this.cardLast4 = last4;
		this.pendingNumberEnc = encryptedUntilSeen;
	}

	/** After the customer has seen the number, nobody can read it again. */
	public void forgetNumber() {
		this.pendingNumberEnc = null;
	}

	public void activate() {
		this.status = CardStatus.ACTIVE;
	}

	public Long getUserId() {
		return userId;
	}

	public String getCardNumberHash() {
		return cardNumberHash;
	}

	public String getCardLast4() {
		return cardLast4;
	}

	public String getPendingNumberEnc() {
		return pendingNumberEnc;
	}

	public String getDocumentFingerprint() {
		return documentFingerprint;
	}

	public CardType getCardType() {
		return cardType;
	}

	public BigDecimal getCreditLimitUsd() {
		return creditLimitUsd;
	}

	public LocalDate getExpiryDate() {
		return expiryDate;
	}

	public CardStatus getStatus() {
		return status;
	}
}
