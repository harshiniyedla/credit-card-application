package com.royalfinance.enums;

/** Where an application is in its journey. */
public enum ApplicationStatus {
	SUBMITTED,
	APPROVED,
	/** Only on older applications. New ones always get a card. These customers may apply again. */
	DOCUMENTS_REQUIRED
}
