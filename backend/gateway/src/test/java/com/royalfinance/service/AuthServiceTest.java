package com.royalfinance.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.royalfinance.dto.RegisterRequest;
import com.royalfinance.entity.User;
import com.royalfinance.exception.ConflictException;
import com.royalfinance.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Tests the rules alone. Mockito replaces the database, so this runs in milliseconds. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	private static final RegisterRequest REQUEST = new RegisterRequest(" Maya@Example.com ", "Sample-pass-1");

	@Mock
	private UserRepository users;
	@Mock
	private PasswordEncoder passwordEncoder;
	@Mock
	private ApplicationEventPublisher events;
	@InjectMocks
	private AuthService authService;

	@Test
	@DisplayName("Saves a customer with a tidy email and a hashed password")
	void savesCustomer() {
		when(passwordEncoder.encode("Sample-pass-1")).thenReturn("hashed");

		authService.register(REQUEST);

		ArgumentCaptor<User> saved = ArgumentCaptor.captor();
		verify(users).saveAndFlush(saved.capture());
		assertThat(saved.getValue().getEmail()).isEqualTo("maya@example.com");
		assertThat(saved.getValue().getPasswordHash()).isEqualTo("hashed");
	}

	@Test
	@DisplayName("A known email is refused before anything is saved")
	void refusesKnownEmail() {
		when(users.findByEmail("maya@example.com"))
				.thenReturn(Optional.of(new User("maya@example.com", "hashed")));

		assertThatThrownBy(() -> authService.register(REQUEST)).isInstanceOf(ConflictException.class);
		verify(users, never()).saveAndFlush(any());
	}

	@Test
	@DisplayName("Two registrations at the same moment: the second gets the normal message")
	void handlesRace() {
		when(users.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

		assertThatThrownBy(() -> authService.register(REQUEST)).isInstanceOf(ConflictException.class);
		verify(events, never()).publishEvent(any(Object.class));
	}
}
