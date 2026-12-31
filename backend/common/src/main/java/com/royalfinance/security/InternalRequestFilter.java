package com.royalfinance.security;

import com.royalfinance.dto.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * Guards the services behind the gateway. Without the shared secret a request is refused,
 * so nobody can skip the login by calling a service directly with a made-up user ID.
 */
@Component
@ConditionalOnProperty("app.internal.gateway-only")
public class InternalRequestFilter extends OncePerRequestFilter {

	private final byte[] secret;
	private final JsonMapper json;

	public InternalRequestFilter(@Value("${app.internal.secret}") String secret, JsonMapper json) {
		this.secret = InternalSecret.check(secret).getBytes(StandardCharsets.UTF_8);
		this.json = json;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return request.getRequestURI().equals("/actuator/health");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String sent = request.getHeader(InternalHeaders.SECRET);
		// isEqual takes the same time for every wrong value, so the secret cannot be guessed bit by bit.
		if (sent != null && MessageDigest.isEqual(secret, sent.getBytes(StandardCharsets.UTF_8))) {
			chain.doFilter(request, response);
			return;
		}
		response.setStatus(HttpServletResponse.SC_FORBIDDEN);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write(json.writeValueAsString(
				ApiError.of(403, "GATEWAY_ONLY", "Use the gateway to reach this service")));
	}
}
