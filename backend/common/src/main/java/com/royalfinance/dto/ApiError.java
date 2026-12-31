package com.royalfinance.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;

/** Every error in the API has this shape. fieldErrors appears only for form mistakes. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(int status, String code, String message, Map<String, String> fieldErrors,
		Instant timestamp) {

	public static ApiError of(int status, String code, String message) {
		return new ApiError(status, code, message, Map.of(), Instant.now());
	}

	public static ApiError validation(Map<String, String> fieldErrors) {
		return new ApiError(400, "VALIDATION_FAILED", "Please correct the highlighted fields",
				fieldErrors, Instant.now());
	}
}
