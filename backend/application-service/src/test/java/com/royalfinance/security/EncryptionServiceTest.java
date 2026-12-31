package com.royalfinance.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EncryptionServiceTest {

	private final EncryptionService encryption = new EncryptionService(key(1));

	@Test
	@DisplayName("Encrypted text can be read again and never looks the same twice")
	void encryptsAndDecrypts() {
		String first = encryption.encrypt("X1234567", "document-number");
		String second = encryption.encrypt("X1234567", "document-number");

		assertThat(first).isNotEqualTo(second).doesNotContain("X1234567");
		assertThat(encryption.decrypt(first, "document-number")).isEqualTo("X1234567");
	}

	@Test
	@DisplayName("A wrong key, a wrong purpose or changed text is refused")
	void refusesWrongUse() {
		String locked = encryption.encrypt("X1234567", "document-number");
		byte[] changed = Base64.getDecoder().decode(locked);
		changed[changed.length - 1] ^= 1;

		assertThatThrownBy(() -> new EncryptionService(key(2)).decrypt(locked, "document-number"))
				.isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> encryption.decrypt(locked, "card-number"))
				.isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> encryption.decrypt(Base64.getEncoder().encodeToString(changed), "document-number"))
				.isInstanceOf(IllegalStateException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "not base64!", "c2hvcnQ="})
	@DisplayName("The app refuses to start with a missing or weak key")
	void refusesBadKey(String badKey) {
		assertThatThrownBy(() -> new EncryptionService(badKey))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("ENCRYPTION_KEY");
	}

	private static String key(int fill) {
		byte[] bytes = new byte[32];
		java.util.Arrays.fill(bytes, (byte) fill);
		return Base64.getEncoder().encodeToString(bytes);
	}
}
