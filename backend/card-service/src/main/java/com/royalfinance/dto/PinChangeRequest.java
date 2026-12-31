package com.royalfinance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PinChangeRequest(
		@NotBlank(message = "Enter your current PIN")
		@Pattern(regexp = "[0-9]{4}", message = "The PIN has 4 digits")
		String currentPin,

		@NotBlank(message = "Choose a new PIN")
		@Pattern(regexp = "[0-9]{4}", message = "The PIN has 4 digits")
		String newPin,

		@NotBlank(message = "Enter the new PIN again")
		String confirmPin) {

	@Override
	public String toString() {
		return "PinChangeRequest[hidden]";
	}
}
