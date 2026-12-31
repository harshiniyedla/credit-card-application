package com.royalfinance.exception;

import com.royalfinance.dto.ApiError;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** PIN errors. Checked before the shared GlobalExceptionHandler. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PinExceptionHandler {

	@ExceptionHandler(PinRefusedException.class)
	ResponseEntity<ApiError> handleRefused(PinRefusedException ex) {
		return ResponseEntity.badRequest().body(ApiError.of(400, "DETAILS_DO_NOT_MATCH", ex.getMessage()));
	}

	@ExceptionHandler(PinLockedException.class)
	ResponseEntity<ApiError> handleLocked(PinLockedException ex) {
		return ResponseEntity.status(HttpStatus.LOCKED).body(ApiError.of(423, "PIN_LOCKED", ex.getMessage()));
	}
}
