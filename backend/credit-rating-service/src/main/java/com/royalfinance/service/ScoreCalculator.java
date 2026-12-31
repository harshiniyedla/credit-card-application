package com.royalfinance.service;

import java.util.List;
import org.springframework.stereotype.Component;

/**
 * The scoring table from the problem statement (Strategy pattern).
 * Rules are checked from top to bottom, and the first one that applies wins.
 * To add a rule, add a row. The rest of the code does not change.
 */
@Component
public class ScoreCalculator {

	private static final List<ScoringRule> RULES = List.of(
			new ScoringRule(a -> a.existingCardCount() >= 2, 300, "You already hold two or more credit cards"),
			new ScoringRule(a -> a.earnsMoreThan(200_000), 500, "Your annual salary is above $200,000"),
			new ScoringRule(a -> a.earnsAtLeast(50_000), 150, "Your annual salary is between $50,000 and $200,000"),
			new ScoringRule(a -> true, 50, "Your annual salary is below $50,000"));

	public ScoringRule calculate(Applicant applicant) {
		return RULES.stream().filter(rule -> rule.applies().test(applicant)).findFirst().orElseThrow();
	}
}
