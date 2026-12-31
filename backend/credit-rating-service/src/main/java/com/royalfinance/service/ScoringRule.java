package com.royalfinance.service;

import java.util.function.Predicate;

/** One row of the scoring table: when it applies, the score, and the reason we show the customer. */
public record ScoringRule(Predicate<Applicant> applies, int score, String reason) {
}
