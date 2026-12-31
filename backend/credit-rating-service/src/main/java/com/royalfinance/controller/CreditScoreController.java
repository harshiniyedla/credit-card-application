package com.royalfinance.controller;

import com.royalfinance.dto.CreditScoreResponse;
import com.royalfinance.security.InternalHeaders;
import com.royalfinance.service.CreditScoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Credit score")
@RestController
public class CreditScoreController {

	private final CreditScoreService creditScoreService;

	public CreditScoreController(CreditScoreService creditScoreService) {
		this.creditScoreService = creditScoreService;
	}

	@Operation(summary = "Show my credit score and the reason")
	@GetMapping("/api/v1/credit-score")
	public CreditScoreResponse getScore(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId) {
		return creditScoreService.getScore(userId);
	}
}
