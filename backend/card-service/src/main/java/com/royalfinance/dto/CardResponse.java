package com.royalfinance.dto;

import com.royalfinance.entity.Card;
import com.royalfinance.enums.CardStatus;
import com.royalfinance.enums.CardType;
import java.math.BigDecimal;
import java.time.LocalDate;

/** The customer's card with a masked number. detailsAvailable: the number and first-time PIN can still be shown once. */
public record CardResponse(CardType cardType, String maskedNumber, BigDecimal creditLimit, String currency,
		LocalDate expiryDate, CardStatus status, boolean detailsAvailable) {

	public static CardResponse from(Card card) {
		return new CardResponse(card.getCardType(), "**** **** **** " + card.getCardLast4(), card.getCreditLimitUsd(),
				"USD", card.getExpiryDate(), card.getStatus(), card.getPendingNumberEnc() != null);
	}
}
