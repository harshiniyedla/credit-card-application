package com.royalfinance.dto;

/** The full number and first-time PIN. Sent once, then never again. */
public record CardDetailsResponse(String cardNumber, String firstTimePin) {

	@Override
	public String toString() {
		return "CardDetailsResponse[hidden]";
	}
}
