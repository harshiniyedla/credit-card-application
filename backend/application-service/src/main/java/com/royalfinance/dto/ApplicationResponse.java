package com.royalfinance.dto;

import com.royalfinance.entity.Application;
import com.royalfinance.enums.ApplicationStatus;
import com.royalfinance.enums.CardType;
import com.royalfinance.enums.DocumentType;
import com.royalfinance.enums.EmploymentType;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * One application as its owner sees it. Only the last four characters of the document are shown.
 * The last five values are empty until the decision is made, usually less than a second later.
 */
public record ApplicationResponse(Long id, String referenceNo, ApplicationStatus status,
		EmploymentType employmentType, String employerName, BigDecimal annualSalary, String currency,
		int existingCardCount, DocumentType documentType, String documentLast4, Instant submittedAt,
		Integer creditScore, CardType cardType, BigDecimal creditLimit, String decisionReason, Instant decidedAt) {

	public static ApplicationResponse from(Application application) {
		return new ApplicationResponse(application.getId(), application.getReferenceNo(),
				application.getStatus(), application.getEmploymentType(), application.getEmployerName(),
				application.getAnnualSalaryUsd(), "USD", application.getExistingCardCount(),
				application.getDocumentType(), application.getDocumentLast4(), application.getSubmittedAt(),
				application.getCreditScore(), application.getCardType(), application.getCreditLimitUsd(),
				application.getDecisionReason(), application.getDecidedAt());
	}
}
