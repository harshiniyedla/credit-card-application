package com.royalfinance.dto;

import com.royalfinance.enums.DocumentType;
import com.royalfinance.enums.EmploymentType;
import com.royalfinance.validation.InputCleaner;
import com.royalfinance.validation.MinimumAge;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** The whole application form: personal, employment and identity details. */
public record ApplicationRequest(
		@NotBlank(message = "Enter your full name")
		@Size(max = 120, message = "Name is too long")
		String fullName,

		@NotBlank(message = "Enter your phone number")
		@Pattern(regexp = "\\+[1-9][0-9]{7,14}", message = "Enter the phone number with country code, such as +12025550142")
		String phone,

		@NotNull(message = "Enter your date of birth")
		@MinimumAge(value = 18, message = "You must be at least 18 years old")
		LocalDate dateOfBirth,

		@NotBlank(message = "Enter your address")
		@Size(max = 300, message = "Address is too long")
		String address,

		@NotNull(message = "Choose your employment type")
		EmploymentType employmentType,

		@Size(max = 120, message = "Employer name is too long")
		String employerName,

		@NotNull(message = "Enter your annual salary")
		@DecimalMin(value = "0", message = "Salary must be zero or more")
		@Digits(integer = 9, fraction = 2, message = "Enter a salary below 1,000,000,000 with at most 2 decimals")
		BigDecimal annualSalary,

		@NotNull(message = "Enter how many credit cards you hold")
		@Min(value = 0, message = "Card count must be zero or more")
		@Max(value = 99, message = "Card count is too high")
		Integer existingCardCount,

		@NotNull(message = "Choose your identity document")
		DocumentType documentType,

		@NotBlank(message = "Enter your document number")
		@Pattern(regexp = "[A-Z0-9]{6,20}", message = "Use 6 to 20 letters and numbers")
		String documentNumber) {

	public ApplicationRequest {
		fullName = InputCleaner.text(fullName);
		phone = InputCleaner.phone(phone);
		address = InputCleaner.text(address);
		employerName = InputCleaner.text(employerName);
		documentNumber = InputCleaner.documentNumber(documentNumber);
	}

	/** Keeps personal details out of the logs. */
	@Override
	public String toString() {
		return "ApplicationRequest[details hidden]";
	}
}
