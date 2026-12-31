package com.royalfinance.security;

/** Headers the gateway adds to every request it passes on. */
public final class InternalHeaders {

	/** Who is logged in. */
	public static final String USER_ID = "X-User-Id";

	/** Proves that the request came from our gateway. */
	public static final String SECRET = "X-Internal-Secret";

	private InternalHeaders() {
	}
}
