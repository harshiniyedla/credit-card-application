package com.royalfinance.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Makes a one-way fingerprint (HMAC-SHA-256). The same text always gives the same fingerprint,
 * so we can check what a customer types without keeping the real number.
 * A secret key is mixed in. Without it, a thief could try all short numbers and PINs.
 */
@Service
@ConditionalOnProperty("app.security.fingerprint-key")
public class FingerprintService {

	private static final String ALGORITHM = "HmacSHA256";

	private final SecretKeySpec key;

	public FingerprintService(@Value("${app.security.fingerprint-key}") String base64Key) {
		this.key = new SecretKeySpec(SecretKeys.read("FINGERPRINT_KEY", base64Key), ALGORITHM);
	}

	/** The user ID is mixed in, so two people with the same document number get different fingerprints. */
	public String ofDocument(Long userId, String documentNumber) {
		return create("document:" + userId + ":" + documentNumber);
	}

	public String ofCardNumber(String cardNumber) {
		return create("card:" + cardNumber);
	}

	public String ofPin(Long userId, String pin) {
		return create("pin:" + userId + ":" + pin);
	}

	/** Takes the same time whether the values are nearly equal or not. */
	public static boolean matches(String first, String second) {
		return MessageDigest.isEqual(first.getBytes(StandardCharsets.UTF_8), second.getBytes(StandardCharsets.UTF_8));
	}

	private String create(String text) {
		try {
			Mac mac = Mac.getInstance(ALGORITHM);
			mac.init(key);
			return HexFormat.of().formatHex(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
		} catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Fingerprint failed", ex);
		}
	}
}
