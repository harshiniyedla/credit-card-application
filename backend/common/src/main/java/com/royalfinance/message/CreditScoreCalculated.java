package com.royalfinance.message;

/** "Here is the score." Sent by credit-rating-service, read by application-service. */
public record CreditScoreCalculated(Long applicationId, Long userId, int score, String reason) {
}
