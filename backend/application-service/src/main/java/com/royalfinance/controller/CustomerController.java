package com.royalfinance.controller;

import com.royalfinance.dto.ContactUpdateRequest;
import com.royalfinance.dto.CustomerResponse;
import com.royalfinance.security.InternalHeaders;
import com.royalfinance.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The logged-in customer's own profile. */
@Tag(name = "Customer profile")
@RestController
@RequestMapping("/api/v1/customers/me")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@Operation(summary = "Show my profile")
	@GetMapping
	public CustomerResponse getProfile(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId) {
		return customerService.getProfile(userId);
	}

	@Operation(summary = "Change my phone and address")
	@PutMapping
	public CustomerResponse updateContact(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId,
			@Valid @RequestBody ContactUpdateRequest request) {
		return customerService.updateContact(userId, request);
	}
}
