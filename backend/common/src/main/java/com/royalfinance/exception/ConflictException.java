package com.royalfinance.exception;

/** The request clashes with data we already have. Becomes HTTP 409. */
public class ConflictException extends RuntimeException {

	private final String code;

	public ConflictException(String code, String message) {
		super(message);
		this.code = code;
	}

	public String getCode() {
		return code;
	}
}
