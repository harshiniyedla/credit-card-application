package com.royalfinance.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PinRulesTest {

	@ParameterizedTest
	@ValueSource(strings = {"0000", "1111", "1234", "4321", "0123", "6789", "9876", "123", "12345", "12a4", ""})
	@DisplayName("Easy or wrongly written PINs are refused")
	void refuses(String pin) {
		assertThat(PinRules.isStrong(pin)).isFalse();
	}

	@ParameterizedTest
	@ValueSource(strings = {"2580", "1357", "1123", "0912", "8901"})
	@DisplayName("Other PINs are allowed")
	void allows(String pin) {
		assertThat(PinRules.isStrong(pin)).isTrue();
	}

	@Test
	@DisplayName("Generated first-time PINs follow the same rules")
	void generatesStrongPins() {
		PinGenerator generator = new PinGenerator();
		assertThat(Stream.generate(generator::generate).limit(2000)).allMatch(PinRules::isStrong);
	}
}
