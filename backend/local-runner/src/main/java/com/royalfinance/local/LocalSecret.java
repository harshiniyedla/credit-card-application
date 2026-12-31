package com.royalfinance.local;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;

/** Makes a random secret the first time, then uses the same one, so old data stays readable. */
final class LocalSecret {

	private LocalSecret() {
	}

	static String readOrCreate(Path file) throws IOException {
		if (Files.notExists(file)) {
			byte[] secret = new byte[32];
			new SecureRandom().nextBytes(secret);
			Files.writeString(file, Base64.getEncoder().encodeToString(secret), StandardOpenOption.CREATE_NEW);
		}
		return Files.readString(file).strip();
	}
}
