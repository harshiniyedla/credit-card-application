package com.royalfinance.validation;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


class MinimumAgeValidatorTest {

	private record Person(@MinimumAge(18) LocalDate born) {
	}

	private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	@DisplayName("Allowed from the 18th birthday, refused the day before")
	void checksTheExactDay() {
		LocalDate eighteenToday = LocalDate.now().minusYears(18);

		assertThat(validator.validate(new Person(eighteenToday))).isEmpty();
		assertThat(validator.validate(new Person(eighteenToday.plusDays(1)))).hasSize(1);
		assertThat(validator.validate(new Person(LocalDate.now().plusYears(1)))).hasSize(1);
	}
}
