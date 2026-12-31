package com.royalfinance.exception;

/** One form field breaks a rule that depends on another field. Becomes HTTP 400. */
public class InvalidFieldException extends RuntimeException {

	private final String field;

	public InvalidFieldException(String field, String message) {
		super(message);
		this.field = field;
	}

	public String getField() {
		return field;
	}
}
