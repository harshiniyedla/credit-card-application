package com.royalfinance.exception;

/** Too many wrong tries. Becomes HTTP 423. */
public class PinLockedException extends RuntimeException {

	public PinLockedException() {
		super("Too many wrong tries. Please try again in 15 minutes");
	}
}
