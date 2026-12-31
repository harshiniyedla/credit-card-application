package com.royalfinance.dto;

import com.royalfinance.validation.InputCleaner;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** What a customer may change on the profile page. Name and date of birth prove identity, so they are not here. */
public record ContactUpdateRequest(
		@NotBlank(message = "Enter your phone number")
		@Pattern(regexp = "\\+[1-9][0-9]{7,14}", message = "Enter the phone number with country code, such as +12025550142")
		String phone,

		@NotBlank(message = "Enter your address")
		@Size(max = 300, message = "Address is too long")
		String address) {

	public ContactUpdateRequest {
		phone = InputCleaner.phone(phone);
		address = InputCleaner.text(address);
	}

	@Override
	public String toString() {
		return "ContactUpdateRequest[details hidden]";
	}
}
