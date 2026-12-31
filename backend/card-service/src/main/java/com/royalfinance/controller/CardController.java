package com.royalfinance.controller;

import com.royalfinance.dto.CardDetailsResponse;
import com.royalfinance.dto.CardResponse;
import com.royalfinance.dto.PinChangeRequest;
import com.royalfinance.dto.PinSetupRequest;
import com.royalfinance.security.InternalHeaders;
import com.royalfinance.service.CardService;
import com.royalfinance.service.PinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** "me" is the logged-in customer. No card number or ID is in the address, so nobody can try someone else's. */
@Tag(name = "Card and PIN")
@RestController
@RequestMapping("/api/v1/cards/me")
public class CardController {

	private final CardService cardService;
	private final PinService pinService;

	public CardController(CardService cardService, PinService pinService) {
		this.cardService = cardService;
		this.pinService = pinService;
	}

	@Operation(summary = "Show my card with a masked number")
	@GetMapping
	public CardResponse getCard(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId) {
		return cardService.getCard(userId);
	}

	@Operation(summary = "Show my full card number and first-time PIN. Works only once")
	@PostMapping("/details")
	public ResponseEntity<CardDetailsResponse> showDetailsOnce(
			@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId) {
		// no-store: the browser must not keep a copy.
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(cardService.showDetailsOnce(userId));
	}

	@Operation(summary = "Set my own PIN for the first time")
	@PostMapping("/pin/setup")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void setUpPin(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId,
			@Valid @RequestBody PinSetupRequest request) {
		pinService.setUp(userId, request);
	}

	@Operation(summary = "Change my PIN later")
	@PostMapping("/pin/change")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePin(@Parameter(hidden = true) @RequestHeader(InternalHeaders.USER_ID) Long userId,
			@Valid @RequestBody PinChangeRequest request) {
		pinService.change(userId, request);
	}
}
