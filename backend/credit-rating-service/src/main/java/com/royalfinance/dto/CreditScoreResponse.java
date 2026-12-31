package com.royalfinance.dto;

import java.time.Instant;

/** The customer's own score, and why. */
public record CreditScoreResponse(int score, String reason, Instant calculatedAt) {
}
