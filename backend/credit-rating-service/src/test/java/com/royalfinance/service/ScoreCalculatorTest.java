package com.royalfinance.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScoreCalculatorTest {

	private final ScoreCalculator calculator = new ScoreCalculator();

	@ParameterizedTest(name = "salary {0} with {1} cards = {2}")
	@CsvSource({
			"0, 0, 50", "49999.99, 1, 50", "50000, 0, 150", "200000, 1, 150", "200000.01, 0, 500",
			"30000, 2, 300", "250000, 3, 300"})
	@DisplayName("Every row of the scoring table, at its exact limits")
	void followsTheTable(BigDecimal salary, int cards, int score) {
		assertThat(calculator.calculate(new Applicant(salary, cards)).score()).isEqualTo(score);
	}
}
