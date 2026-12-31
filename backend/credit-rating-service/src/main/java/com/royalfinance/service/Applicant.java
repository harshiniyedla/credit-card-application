package com.royalfinance.service;

import java.math.BigDecimal;

/** The two facts the scoring rules look at. */
public record Applicant(BigDecimal annualSalaryUsd, int existingCardCount) {

	boolean earnsMoreThan(long dollars) {
		return annualSalaryUsd.compareTo(BigDecimal.valueOf(dollars)) > 0;
	}

	boolean earnsAtLeast(long dollars) {
		return annualSalaryUsd.compareTo(BigDecimal.valueOf(dollars)) >= 0;
	}
}
