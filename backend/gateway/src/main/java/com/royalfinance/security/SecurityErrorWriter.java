package com.royalfinance.security;

import com.royalfinance.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Security checks run before our controllers, so GlobalExceptionHandler cannot catch their errors.
 * This class sends them in the same JSON shape.
 */
@Component
public class SecurityErrorWriter implements AuthenticationEntryPoint, AccessDeniedHandler {

	private final JsonMapper json;

	public SecurityErrorWriter(JsonMapper json) {
		this.json = json;
	}

	/** Nobody is logged in: 401. */
	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException ex) throws IOException {
		write(response, ApiError.of(401, "NOT_LOGGED_IN", "Please log in"));
	}

	/** The CSRF token is missing or old, or the person may not do this: 403. */
	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException ex) throws IOException {
		ApiError error = ex instanceof CsrfException
				? ApiError.of(403, "CSRF_TOKEN_INVALID", "Security token missing or expired. Please try again")
				: ApiError.of(403, "FORBIDDEN", "You are not allowed to do this");
		write(response, error);
	}

	private void write(HttpServletResponse response, ApiError error) throws IOException {
		response.setStatus(error.status());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(json.writeValueAsString(error));
	}
}
