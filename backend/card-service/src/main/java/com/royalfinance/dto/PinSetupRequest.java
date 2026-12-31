package com.royalfinance.dto;

import com.royalfinance.validation.InputCleaner;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Everything the problem statement asks for in Flow 4. */
public record PinSetupRequest(
		@NotBlank(message = "Enter your card number")
		@Pattern(regexp = "[0-9]{16}", message = "The card number has 16 digits")
		String cardNumber,

		@NotBlank(message = "Enter your first-time PIN")
		@Pattern(regexp = "[0-9]{4}", message = "The PIN has 4 digits")
		String firstTimePin,

		@NotBlank(message = "Enter the document number from your application")
		@Pattern(regexp = "[A-Z0-9]{6,20}", message = "Use 6 to 20 letters and numbers")
		String documentNumber,

		@NotBlank(message = "Choose a new PIN")
		@Pattern(regexp = "[0-9]{4}", message = "The PIN has 4 digits")
		String newPin,

		@NotBlank(message = "Enter the new PIN again")
		String confirmPin) {

	public PinSetupRequest {
		cardNumber = cardNumber == null ? null : cardNumber.replaceAll("[\\s-]", "");
		documentNumber = InputCleaner.documentNumber(documentNumber);
	}

	@Override
	public String toString() {
		return "PinSetupRequest[hidden]";
	}
}
