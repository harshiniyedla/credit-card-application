package com.royalfinance.controller;

import com.royalfinance.dto.CsrfResponse;
import com.royalfinance.dto.LoginRequest;
import com.royalfinance.dto.RegisterRequest;
import com.royalfinance.dto.UserResponse;
import com.royalfinance.security.AppUserDetails;
import com.royalfinance.security.SessionLoginService;
import com.royalfinance.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Register, log in, and "who am I". Logout is handled by Spring Security (see SecurityConfig). */
@Tag(name = "Authentication")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthService authService;
	private final SessionLoginService sessionLoginService;

	public AuthController(AuthService authService, SessionLoginService sessionLoginService) {
		this.authService = authService;
		this.sessionLoginService = sessionLoginService;
	}

	@Operation(summary = "Get the CSRF token. Ask again after login and after logout")
	@GetMapping("/csrf")
	public CsrfResponse csrf(@Parameter(hidden = true) CsrfToken token) {
		return new CsrfResponse(token.getHeaderName(), token.getToken());
	}

	@Operation(summary = "Create a customer login")
	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@Operation(summary = "Log in and start a session")
	@PostMapping("/login")
	public UserResponse login(@Valid @RequestBody LoginRequest login, HttpServletRequest request,
			HttpServletResponse response) {
		return toResponse(sessionLoginService.logIn(login.email(), login.password(), request, response));
	}

	@Operation(summary = "Show who is logged in")
	@GetMapping("/me")
	public UserResponse me(@Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails user) {
		return toResponse(user);
	}

	private static UserResponse toResponse(AppUserDetails user) {
		return new UserResponse(user.getId(), user.getUsername());
	}
}
