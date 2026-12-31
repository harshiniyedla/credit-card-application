package com.royalfinance.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Locks and unlocks sensitive text with AES-256-GCM.
 * Unlike BCrypt, encrypted text can be read again, but only with the secret key.
 * Used only by services that have an encryption key in their settings. The key comes from ENCRYPTION_KEY and is never stored in the database or the code.
 */
@Service
@ConditionalOnProperty("app.security.encryption-key")
public class EncryptionService {

	private static final String ALGORITHM = "AES/GCM/NoPadding";
	private static final int NONCE_BYTES = 12;
	private static final int TAG_BITS = 128;

	private final SecretKey key;
	private final SecureRandom random = new SecureRandom();

	public EncryptionService(@Value("${app.security.encryption-key}") String base64Key) {
		this.key = new SecretKeySpec(SecretKeys.read("ENCRYPTION_KEY", base64Key), "AES");
	}

	/**
	 * Encrypts the text. A new random nonce each time means the same text never looks the same twice.
	 * The purpose (such as "document-number") must be the same when decrypting.
	 */
	public String encrypt(String text, String purpose) {
		byte[] nonce = new byte[NONCE_BYTES];
		random.nextBytes(nonce);
		try {
			Cipher cipher = cipher(Cipher.ENCRYPT_MODE, nonce, purpose);
			byte[] locked = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
			byte[] result = ByteBuffer.allocate(nonce.length + locked.length).put(nonce).put(locked).array();
			return Base64.getEncoder().encodeToString(result);
		} catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Encryption failed", ex);
		}
	}

	/** Reads encrypted text again. Fails if the key or purpose is wrong, or the text was changed. */
	public String decrypt(String encrypted, String purpose) {
		try {
			ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(encrypted));
			byte[] nonce = new byte[NONCE_BYTES];
			buffer.get(nonce);
			byte[] locked = new byte[buffer.remaining()];
			buffer.get(locked);
			byte[] text = cipher(Cipher.DECRYPT_MODE, nonce, purpose).doFinal(locked);
			return new String(text, StandardCharsets.UTF_8);
		} catch (GeneralSecurityException | RuntimeException ex) {
			throw new IllegalStateException("Decryption failed", ex);
		}
	}

	private Cipher cipher(int mode, byte[] nonce, String purpose) throws GeneralSecurityException {
		Cipher cipher = Cipher.getInstance(ALGORITHM);
		cipher.init(mode, key, new GCMParameterSpec(TAG_BITS, nonce));
		cipher.updateAAD(purpose.getBytes(StandardCharsets.UTF_8));
		return cipher;
	}
}
