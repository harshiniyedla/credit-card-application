package com.royalfinance;

import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Gives every test run new random secrets, before the app starts.
 * Spring finds this class through META-INF/spring.factories.
 */
public class TestSecrets implements ApplicationContextInitializer<ConfigurableApplicationContext> {

	public static final String INTERNAL_SECRET = randomKey();
	private static final String ENCRYPTION_KEY = randomKey();
	private static final String FINGERPRINT_KEY = randomKey();

	@Override
	public void initialize(ConfigurableApplicationContext context) {
		TestPropertyValues.of("app.internal.secret=" + INTERNAL_SECRET,
				"app.security.encryption-key=" + ENCRYPTION_KEY,
				"app.security.fingerprint-key=" + FINGERPRINT_KEY).applyTo(context);
	}

	private static String randomKey() {
		byte[] key = new byte[32];
		new SecureRandom().nextBytes(key);
		return Base64.getEncoder().encodeToString(key);
	}
}
