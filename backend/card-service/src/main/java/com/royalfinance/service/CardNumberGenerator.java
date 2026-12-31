package com.royalfinance.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/**
 * Makes demo card numbers: 16 digits that pass the Luhn check, like real cards.
 * They start with 9999, which no card network uses, so they can never be a real card.
 */
@Component
public class CardNumberGenerator {

	private static final String DEMO_PREFIX = "9999";
	private static final int DIGITS_BEFORE_CHECK = 15;

	private final SecureRandom random = new SecureRandom();

	public String generate() {
		StringBuilder number = new StringBuilder(DEMO_PREFIX);
		while (number.length() < DIGITS_BEFORE_CHECK) {
			number.append(random.nextInt(10));
		}
		return number.append(checkDigit(number)).toString();
	}

	/** Luhn: from the right, double every second digit. The check digit makes the total end in 0. */
	private static int checkDigit(CharSequence digits) {
		int total = 0;
		for (int i = 0; i < digits.length(); i++) {
			int digit = digits.charAt(digits.length() - 1 - i) - '0';
			int value = i % 2 == 0 ? digit * 2 : digit;
			total += value > 9 ? value - 9 : value;
		}
		return (10 - total % 10) % 10;
	}
}
