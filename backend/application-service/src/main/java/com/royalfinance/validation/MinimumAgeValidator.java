package com.royalfinance.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;

/** The check behind @MinimumAge. */
public class MinimumAgeValidator implements ConstraintValidator<MinimumAge, LocalDate> {

	private int years;

	@Override
	public void initialize(MinimumAge rule) {
		years = rule.value();
	}

	/** An empty date is left to @NotNull, so the person sees only one message. */
	@Override
	public boolean isValid(LocalDate dateOfBirth, ConstraintValidatorContext context) {
		return dateOfBirth == null || !dateOfBirth.plusYears(years).isAfter(LocalDate.now());
	}
}
