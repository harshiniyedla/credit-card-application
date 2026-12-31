package com.royalfinance.exception;

import com.royalfinance.dto.ApiError;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Login errors. Checked before the shared GlobalExceptionHandler. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoginExceptionHandler {

	/** One message for every login problem, so nobody can find out which emails have accounts. */
	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ApiError> handleLoginFailure(AuthenticationException ex) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ApiError.of(401, "INVALID_LOGIN", "Wrong email or password"));
	}
}
