package com.royalfinance.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.royalfinance.dto.PinChangeRequest;
import com.royalfinance.entity.Card;
import com.royalfinance.entity.PinCredential;
import com.royalfinance.enums.CardType;
import com.royalfinance.exception.InvalidFieldException;
import com.royalfinance.exception.PinLockedException;
import com.royalfinance.exception.PinRefusedException;
import com.royalfinance.repository.PinCredentialRepository;
import com.royalfinance.security.FingerprintService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Checks the PIN rules alone. The database and hashing are replaced by Mockito stand-ins. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PinServiceTest {

	@Mock
	private PinCredentialRepository pins;
	@Mock
	private FingerprintService fingerprints;
	@Mock
	private PasswordEncoder pinEncoder;
	@Mock
	private ApplicationEventPublisher events;
	@InjectMocks
	private PinService pinService;

	private PinCredential pin;

	@BeforeEach
	void prepareCard() {
		Card card = new Card(1L, 7L, CardType.GOLD, BigDecimal.TEN, LocalDate.now(), "document");
		card.activate();
		pin = new PinCredential(card, "old-hash", null);
		when(pins.findForUpdate(7L)).thenReturn(Optional.of(pin));
		when(fingerprints.ofPin(anyLong(), anyString())).thenAnswer(call -> call.getArgument(1));
		when(pinEncoder.matches("2580", "old-hash")).thenReturn(true);
		when(pinEncoder.encode("1357")).thenReturn("new-hash");
	}

	@Test
	@DisplayName("The right current PIN saves the new hash")
	void changesPin() {
		pinService.change(7L, new PinChangeRequest("2580", "1357", "1357"));
		assertThat(pin.getPinHash()).isEqualTo("new-hash");
	}

	@Test
	@DisplayName("A weak, repeated or mistyped new PIN is refused before the database is used")
	void refusesBadNewPin() {
		assertThatThrownBy(() -> pinService.change(7L, new PinChangeRequest("2580", "1234", "1234")))
				.isInstanceOf(InvalidFieldException.class);
		assertThatThrownBy(() -> pinService.change(7L, new PinChangeRequest("2580", "2580", "2580")))
				.isInstanceOf(InvalidFieldException.class);
		assertThatThrownBy(() -> pinService.change(7L, new PinChangeRequest("2580", "1357", "1358")))
				.isInstanceOf(InvalidFieldException.class);
		verify(pins, never()).findForUpdate(any());
	}

	@Test
	@DisplayName("The third wrong PIN locks the card, and then even the right PIN is refused")
	void locksAfterThree() {
		PinChangeRequest wrong = new PinChangeRequest("9753", "1357", "1357");
		assertThatThrownBy(() -> pinService.change(7L, wrong)).isInstanceOf(PinRefusedException.class).hasMessageContaining("2");
		assertThatThrownBy(() -> pinService.change(7L, wrong)).isInstanceOf(PinRefusedException.class).hasMessageContaining("1");
		assertThatThrownBy(() -> pinService.change(7L, wrong)).isInstanceOf(PinLockedException.class);
		assertThatThrownBy(() -> pinService.change(7L, new PinChangeRequest("2580", "1357", "1357")))
				.isInstanceOf(PinLockedException.class);
		assertThat(pin.getPinHash()).isEqualTo("old-hash");
	}
}
