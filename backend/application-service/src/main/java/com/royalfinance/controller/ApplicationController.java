package com.royalfinance.controller;

import com.royalfinance.dto.ApplicationRequest;
import com.royalfinance.dto.ApplicationResponse;
import com.royalfinance.dto.PageResponse;
import com.royalfinance.security.InternalHeaders;
import com.royalfinance.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Submit and view card applications. The user ID comes from the gateway, never from the form. */
@Tag(name = "Applications")
@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

	private final ApplicationService applicationService;

	public ApplicationController(ApplicationService applicationService) {
		this.applicationService = applicationService;
	}

	@Operation(summary = "Submit an application")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApplicationResponse submit(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId,
			@Valid @RequestBody ApplicationRequest request) {
		return applicationService.submit(userId, request);
	}

	@Operation(summary = "List my applications, newest first")
	@GetMapping
	public PageResponse<ApplicationResponse> list(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId,
			@RequestParam(defaultValue = "0") @Min(0) @Max(100_000) int page,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
		return applicationService.list(userId, page, size);
	}

	@Operation(summary = "Show one of my applications")
	@GetMapping("/{id}")
	public ApplicationResponse get(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId,
			@PathVariable Long id) {
		return applicationService.get(userId, id);
	}
}
