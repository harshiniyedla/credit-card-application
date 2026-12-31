package com.royalfinance.security;

import com.royalfinance.entity.User;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.enums.AuditOutcome;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

/** Checks the password and starts a safe session. */
@Service
public class SessionLoginService {

	private final AuthenticationManager authenticationManager;
	private final SessionAuthenticationStrategy sessionStrategy;
	private final SecurityContextRepository contextRepository;
	private final UserRepository users;
	private final ApplicationEventPublisher events;

	public SessionLoginService(AuthenticationManager authenticationManager,
			SessionAuthenticationStrategy sessionStrategy, SecurityContextRepository contextRepository,
			UserRepository users, ApplicationEventPublisher events) {
		this.authenticationManager = authenticationManager;
		this.sessionStrategy = sessionStrategy;
		this.contextRepository = contextRepository;
		this.users = users;
		this.events = events;
	}

	public AppUserDetails logIn(String email, String password, HttpServletRequest request,
			HttpServletResponse response) {
		Authentication authentication = checkPassword(email, password);

		// New session ID and new CSRF token, so anything from before login is useless to an attacker.
		sessionStrategy.onAuthentication(authentication, request, response);

		// Remember the person in the session for the next requests.
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		contextRepository.saveContext(context, request, response);

		AppUserDetails user = (AppUserDetails) authentication.getPrincipal();
		events.publishEvent(AuditEvent.userSuccess(user.getId(), AuditAction.LOGIN_SUCCEEDED));
		return user;
	}

	private Authentication checkPassword(String email, String password) {
		try {
			return authenticationManager.authenticate(
					UsernamePasswordAuthenticationToken.unauthenticated(email, password));
		} catch (AuthenticationException ex) {
			// The typed email is not recorded, because people sometimes type a password there.
			Long userId = users.findByEmail(email).map(User::getId).orElse(null);
			events.publishEvent(new AuditEvent(null, AuditAction.LOGIN_FAILED, "USER", userId,
					AuditOutcome.FAILURE, userId == null ? "Unknown email" : "Login refused"));
			throw ex;
		}
	}
}
