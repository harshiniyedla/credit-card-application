package com.royalfinance.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;

/** What a new customer sends. */
public record RegisterRequest(
		@NotBlank(message = "Enter your email address")
		@Email(message = "Enter a valid email address, such as maya@example.com")
		@Size(max = 254, message = "Email address is too long")
		String email,

		// BCrypt reads at most 72 bytes, so longer passwords are refused instead of being cut.
		@NotBlank(message = "Enter a password")
		@Size(min = 8, max = 72, message = "Use 8 to 72 characters")
		@Pattern(regexp = "(?=.*[A-Za-z])(?=.*[0-9])[\\x20-\\x7E]*",
				message = "Use at least one letter and one number, with English letters, numbers and symbols only")
		String password) {

	public RegisterRequest {
		email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
	}

	/** Java prints every field of a record by default. This keeps the password out of the logs. */
	@Override
	public String toString() {
		return "RegisterRequest[password hidden]";
	}
}
