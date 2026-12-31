package com.royalfinance.security;

/** Checks the shared secret at startup, in the gateway and in every service. */
public final class InternalSecret {

	private static final int MINIMUM_LENGTH = 32;

	private InternalSecret() {
	}

	public static String check(String secret) {
		if (secret == null || secret.length() < MINIMUM_LENGTH) {
			throw new IllegalStateException("INTERNAL_SECRET must have at least 32 characters. See README.md");
		}
		return secret;
	}
}
