package com.royalfinance.exception;

/** The details do not match. We never say which one was wrong. Becomes HTTP 400. */
public class PinRefusedException extends RuntimeException {

	public PinRefusedException(String message) {
		super(message);
	}
}
