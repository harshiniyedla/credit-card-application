package com.royalfinance.entity;

import com.royalfinance.enums.ApplicationStatus;
import com.royalfinance.enums.CardType;
import com.royalfinance.enums.DocumentType;
import com.royalfinance.enums.EmploymentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** One request for a card, with the details as they were on that day. */
@Entity
@Table(name = "applications")
public class Application extends BaseEntity {

	@Column(name = "reference_no", nullable = false, updatable = false, length = 20)
	private String referenceNo;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, updatable = false)
	private Customer customer;

	@Enumerated(EnumType.STRING)
	@Column(name = "employment_type", nullable = false, length = 20)
	private EmploymentType employmentType;

	@Column(name = "employer_name", length = 120)
	private String employerName;

	@Column(name = "annual_salary_usd", nullable = false, precision = 14, scale = 2)
	private BigDecimal annualSalaryUsd;

	@Column(name = "existing_card_count", nullable = false)
	private int existingCardCount;

	@Enumerated(EnumType.STRING)
	@Column(name = "document_type", nullable = false, length = 20)
	private DocumentType documentType;

	@Column(name = "document_number_enc", nullable = false)
	private String documentNumberEnc;

	@Column(name = "document_last4", nullable = false, length = 4)
	private String documentLast4;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 25)
	private ApplicationStatus status = ApplicationStatus.SUBMITTED;

	@Column(name = "submitted_at", nullable = false, updatable = false)
	private Instant submittedAt = Instant.now();

	@Column(name = "credit_score")
	private Integer creditScore;

	@Enumerated(EnumType.STRING)
	@Column(name = "card_type", length = 20)
	private CardType cardType;

	@Column(name = "credit_limit_usd", precision = 14, scale = 2)
	private BigDecimal creditLimitUsd;

	@Column(name = "decision_reason", length = 300)
	private String decisionReason;

	@Column(name = "decided_at")
	private Instant decidedAt;

	@Column(name = "card_requested_at")
	private Instant cardRequestedAt;

	protected Application() {
	}

	private Application(Builder builder) {
		this.referenceNo = builder.referenceNo;
		this.customer = builder.customer;
		this.employmentType = builder.employmentType;
		this.employerName = builder.employerName;
		this.annualSalaryUsd = builder.annualSalaryUsd;
		this.existingCardCount = builder.existingCardCount;
		this.documentType = builder.documentType;
		this.documentNumberEnc = builder.documentNumberEnc;
		this.documentLast4 = builder.documentLast4;
	}

	/** Builder pattern: each value has a name, so many values cannot be mixed up. */
	public static Builder builder(String referenceNo, Customer customer) {
		return new Builder(referenceNo, customer);
	}

	public static final class Builder {

		private final String referenceNo;
		private final Customer customer;
		private EmploymentType employmentType;
		private String employerName;
		private BigDecimal annualSalaryUsd;
		private int existingCardCount;
		private DocumentType documentType;
		private String documentNumberEnc;
		private String documentLast4;

		private Builder(String referenceNo, Customer customer) {
			this.referenceNo = referenceNo;
			this.customer = customer;
		}

		public Builder employment(EmploymentType type, String employerName) {
			this.employmentType = type;
			this.employerName = employerName;
			return this;
		}

		public Builder annualSalaryUsd(BigDecimal annualSalaryUsd) {
			this.annualSalaryUsd = annualSalaryUsd;
			return this;
		}

		public Builder existingCardCount(int existingCardCount) {
			this.existingCardCount = existingCardCount;
			return this;
		}

		public Builder document(DocumentType type, String encryptedNumber, String last4) {
			this.documentType = type;
			this.documentNumberEnc = encryptedNumber;
			this.documentLast4 = last4;
			return this;
		}

		public Application build() {
			return new Application(this);
		}
	}

	/** The score gives a card: approve with that card and its limit. */
	public void approve(int score, String reason, CardType card) {
		decide(ApplicationStatus.APPROVED, score, reason);
		this.cardType = card;
		this.creditLimitUsd = card.getLimitUsd();
	}

	/** The score gives no card: ask for more documents. */
	public void requestDocuments(int score, String reason) {
		decide(ApplicationStatus.DOCUMENTS_REQUIRED, score, reason);
	}

	/** Kafka has the message for card-service, so it does not need to be sent again. */
	public void markCardRequested() {
		this.cardRequestedAt = Instant.now();
	}

	private void decide(ApplicationStatus newStatus, int score, String reason) {
		this.status = newStatus;
		this.creditScore = score;
		this.decisionReason = reason;
		this.decidedAt = Instant.now();
	}

	public Integer getCreditScore() {
		return creditScore;
	}

	public CardType getCardType() {
		return cardType;
	}

	public BigDecimal getCreditLimitUsd() {
		return creditLimitUsd;
	}

	public String getDecisionReason() {
		return decisionReason;
	}

	public Instant getDecidedAt() {
		return decidedAt;
	}

	public String getReferenceNo() {
		return referenceNo;
	}

	public Customer getCustomer() {
		return customer;
	}

	public EmploymentType getEmploymentType() {
		return employmentType;
	}

	public String getEmployerName() {
		return employerName;
	}

	public BigDecimal getAnnualSalaryUsd() {
		return annualSalaryUsd;
	}

	public int getExistingCardCount() {
		return existingCardCount;
	}

	public DocumentType getDocumentType() {
		return documentType;
	}

	public String getDocumentNumberEnc() {
		return documentNumberEnc;
	}

	public String getDocumentLast4() {
		return documentLast4;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public Instant getSubmittedAt() {
		return submittedAt;
	}
}
