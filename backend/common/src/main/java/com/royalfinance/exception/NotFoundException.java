package com.royalfinance.exception;

/** The record does not exist, or belongs to someone else. Becomes HTTP 404. */
public class NotFoundException extends RuntimeException {

	public NotFoundException(String message) {
		super(message);
	}
}
