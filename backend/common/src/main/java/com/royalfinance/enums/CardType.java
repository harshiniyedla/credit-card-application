package com.royalfinance.enums;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

/** The decision table from the problem statement: which score gives which card and limit. */
public enum CardType {
	PLATINUM(500, 40_000),
	GOLD(300, 20_000),
	VISA(150, 10_000);

	private final int score;
	private final BigDecimal limitUsd;

	CardType(int score, long limitUsd) {
		this.score = score;
		this.limitUsd = BigDecimal.valueOf(limitUsd);
	}

	public BigDecimal getLimitUsd() {
		return limitUsd;
	}

	/** Empty when the score gives no card, so documents are needed. */
	public static Optional<CardType> forScore(int score) {
		return Arrays.stream(values()).filter(type -> type.score == score).findFirst();
	}
}
