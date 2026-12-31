package com.royalfinance.message;

import java.math.BigDecimal;

/**
 * "A customer has applied." Sent by application-service, read by credit-rating-service.
 * It carries only what scoring needs: no name, phone or document number.
 */
public record ApplicationSubmitted(Long applicationId, Long userId, BigDecimal annualSalaryUsd,
		int existingCardCount) {
}
