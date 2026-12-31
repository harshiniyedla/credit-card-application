package com.royalfinance.security;

import java.util.Base64;

/** Reads a secret key from the settings and stops the app at startup if it is missing or weak. */
final class SecretKeys {

	private static final int KEY_BYTES = 32;

	private SecretKeys() {
	}

	static byte[] read(String name, String base64Key) {
		byte[] bytes;
		try {
			bytes = Base64.getDecoder().decode(base64Key.strip());
		} catch (IllegalArgumentException ex) {
			bytes = new byte[0];
		}
		if (bytes.length != KEY_BYTES) {
			// Name the setting, but never print the key.
			throw new IllegalStateException(name + " must be 32 random bytes in Base64. See README.md");
		}
		return bytes;
	}
}
