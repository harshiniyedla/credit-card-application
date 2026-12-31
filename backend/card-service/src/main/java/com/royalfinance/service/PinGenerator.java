package com.royalfinance.service;

import java.security.SecureRandom;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/** Makes a random first-time PIN that follows the same rules as the customer's own PIN. */
@Component
public class PinGenerator {

	private final SecureRandom random = new SecureRandom();

	public String generate() {
		return Stream.generate(() -> String.format("%04d", random.nextInt(10_000)))
				.filter(PinRules::isStrong)
				.findFirst().orElseThrow();
	}
}
