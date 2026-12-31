package com.royalfinance.service;

import com.royalfinance.dto.RegisterRequest;
import com.royalfinance.dto.UserResponse;
import com.royalfinance.entity.User;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.exception.ConflictException;
import com.royalfinance.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The rules for creating a customer login. */
@Service
public class AuthService {

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final ApplicationEventPublisher events;

	public AuthService(UserRepository users, PasswordEncoder passwordEncoder, ApplicationEventPublisher events) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.events = events;
	}

	/** Saves the user and the audit entry together. */
	@Transactional
	public UserResponse register(RegisterRequest request) {
		if (users.findByEmail(request.email()).isPresent()) {
			throw emailAlreadyUsed();
		}

		User user = new User(request.email(), passwordEncoder.encode(request.password()));
		try {
			users.saveAndFlush(user);
		} catch (DataIntegrityViolationException ex) {
			// Two people sent the same email at the same moment. The database let only one in.
			throw emailAlreadyUsed();
		}

		events.publishEvent(AuditEvent.userSuccess(user.getId(), AuditAction.CUSTOMER_REGISTERED));
		return new UserResponse(user.getId(), user.getEmail());
	}

	private static ConflictException emailAlreadyUsed() {
		return new ConflictException("EMAIL_ALREADY_USED", "This email address already has an account");
	}
}
