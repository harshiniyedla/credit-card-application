package com.royalfinance.exception;

import com.royalfinance.dto.ApiError;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** The one place that turns Java exceptions into clear JSON errors. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/** A form field is wrong: tell the person which field and why. */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		return ResponseEntity.badRequest().body(ApiError.validation(fieldErrors));
	}

	/** Other mistakes Spring finds itself, such as broken JSON or an address that does not exist. */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		if (status.is5xxServerError()) {
			log.error("Request failed", ex);
		}
		HttpStatus known = HttpStatus.resolve(status.value());
		String code = known == null ? "REQUEST_FAILED" : known.name();
		String message = switch (status.value()) {
			case 400 -> "The request is not valid. Check the values you sent";
			case 404 -> "Not found";
			case 405 -> "This address does not support that method";
			case 415 -> "Send the request as JSON";
			default -> status.is5xxServerError() ? "Something went wrong. Please try again"
					: "The request could not be completed";
		};
		return ResponseEntity.status(status).headers(headers)
				.body(ApiError.of(status.value(), code, message));
	}

	@ExceptionHandler(InvalidFieldException.class)
	ResponseEntity<ApiError> handleInvalidField(InvalidFieldException ex) {
		return ResponseEntity.badRequest().body(ApiError.validation(Map.of(ex.getField(), ex.getMessage())));
	}

	@ExceptionHandler(NotFoundException.class)
	ResponseEntity<ApiError> handleNotFound(NotFoundException ex) {
		return error(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage());
	}

	@ExceptionHandler(ConflictException.class)
	ResponseEntity<ApiError> handleConflict(ConflictException ex) {
		return error(HttpStatus.CONFLICT, ex.getCode(), ex.getMessage());
	}

	/** A database rule refused the data. The database message stays in the log. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	ResponseEntity<ApiError> handleDatabaseRule(DataIntegrityViolationException ex) {
		log.warn("A database rule refused a change: {}", ex.getClass().getSimpleName());
		return error(HttpStatus.CONFLICT, "CONFLICT", "This clashes with information we already have");
	}

	/** Another service is not running or too slow. */
	@ExceptionHandler(ResourceAccessException.class)
	ResponseEntity<ApiError> handleServiceDown(ResourceAccessException ex) {
		log.warn("Another service did not answer: {}", ex.getClass().getSimpleName());
		return error(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE",
				"This part of the bank is not available right now. Please try again soon");
	}

	/** Anything unexpected: full details in the log, nothing internal in the response. */
	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiError> handleUnexpected(Exception ex) {
		log.error("Unexpected error", ex);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR", "Something went wrong. Please try again");
	}

	private static ResponseEntity<ApiError> error(HttpStatus status, String code, String message) {
		return ResponseEntity.status(status).body(ApiError.of(status.value(), code, message));
	}
}
