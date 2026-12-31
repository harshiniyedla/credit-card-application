package com.royalfinance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PinConfig {

	/** BCrypt is slow on purpose, so stolen PIN hashes are hard to guess. */
	@Bean
	PasswordEncoder pinEncoder() {
		return new BCryptPasswordEncoder(12);
	}
}
