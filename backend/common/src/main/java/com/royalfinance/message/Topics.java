package com.royalfinance.message;

/** The names of our Kafka topics. A topic is like a mailbox that other services read. */
public final class Topics {

	public static final String APPLICATION_SUBMITTED = "application-submitted";
	public static final String CREDIT_SCORE_CALCULATED = "credit-score-calculated";
	public static final String APPLICATION_APPROVED = "application-approved";

	private Topics() {
	}
}
