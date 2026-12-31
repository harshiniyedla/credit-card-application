package com.royalfinance.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CardNumberGeneratorTest {

	@Test
	@DisplayName("Numbers have 16 digits, start with the demo prefix 9999, pass the Luhn check and differ")
	void generatesValidNumbers() {
		CardNumberGenerator generator = new CardNumberGenerator();
		List<String> numbers = Stream.generate(generator::generate).limit(1000).toList();

		assertThat(numbers).allMatch(number -> number.matches("9999[0-9]{12}"))
				.allMatch(CardNumberGeneratorTest::passesLuhn)
				.doesNotHaveDuplicates();
	}

	/** Checked in a different way from the generator: left to right, with the check digit included. */
	private static boolean passesLuhn(String number) {
		int[] doubled = {0, 2, 4, 6, 8, 1, 3, 5, 7, 9};
		int total = 0;
		for (int i = 0; i < 16; i++) {
			int digit = number.charAt(i) - '0';
			total += i % 2 == 0 ? doubled[digit] : digit;
		}
		return total % 10 == 0;
	}
}
