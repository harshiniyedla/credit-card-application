package com.royalfinance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		@NotBlank(message = "Enter your email address")
		@Size(max = 254, message = "Email address is too long")
		String email,

		@NotBlank(message = "Enter your password")
		@Size(max = 200, message = "Password is too long")
		String password) {

	public LoginRequest {
		email = email == null ? null : email.strip();
	}

	@Override
	public String toString() {
		return "LoginRequest[password hidden]";
	}
}
