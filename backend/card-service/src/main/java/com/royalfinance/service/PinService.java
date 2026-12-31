package com.royalfinance.service;

import com.royalfinance.dto.PinChangeRequest;
import com.royalfinance.dto.PinSetupRequest;
import com.royalfinance.entity.Card;
import com.royalfinance.entity.PinCredential;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.enums.AuditOutcome;
import com.royalfinance.enums.CardStatus;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.exception.ConflictException;
import com.royalfinance.exception.InvalidFieldException;
import com.royalfinance.exception.PinLockedException;
import com.royalfinance.exception.PinRefusedException;
import com.royalfinance.repository.PinCredentialRepository;
import com.royalfinance.security.FingerprintService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Setting and changing the PIN. The new PIN and its audit entry are saved together, or not at all.
 * noRollbackFor: a wrong try gives an error, but the failure count must still be saved.
 */
@Service
@Transactional(noRollbackFor = {PinRefusedException.class, PinLockedException.class})
public class PinService {

	private final PinCredentialRepository pins;
	private final FingerprintService fingerprints;
	private final PasswordEncoder pinEncoder;
	private final ApplicationEventPublisher events;

	public PinService(PinCredentialRepository pins, FingerprintService fingerprints, PasswordEncoder pinEncoder,
			ApplicationEventPublisher events) {
		this.pins = pins;
		this.fingerprints = fingerprints;
		this.pinEncoder = pinEncoder;
		this.events = events;
	}

	/** First time: check card number, first-time PIN and document number, then save the new PIN. */
	public void setUp(Long userId, PinSetupRequest request) {
		checkNewPin(request.newPin(), request.confirmPin(), request.firstTimePin());
		PinCredential pin = find(userId);
		Card card = pin.getCard();
		if (card.getStatus() == CardStatus.ACTIVE) {
			throw new ConflictException("PIN_ALREADY_SET", "Your PIN is already set. You can change it instead");
		}

		boolean numberMatches = FingerprintService.matches(card.getCardNumberHash(),
				fingerprints.ofCardNumber(request.cardNumber()));
		boolean documentMatches = FingerprintService.matches(card.getDocumentFingerprint(),
				fingerprints.ofDocument(userId, request.documentNumber()));
		boolean pinMatches = pinMatches(pin, request.firstTimePin());
		refuseUnless(numberMatches && documentMatches && pinMatches, pin);

		save(pin, request.newPin(), AuditAction.PIN_SET_UP);
		card.forgetNumber();
		card.activate();
	}

	/** Later: the current PIN is enough, because the customer is logged in. */
	public void change(Long userId, PinChangeRequest request) {
		checkNewPin(request.newPin(), request.confirmPin(), request.currentPin());
		PinCredential pin = find(userId);
		if (pin.getCard().getStatus() != CardStatus.ACTIVE) {
			throw new ConflictException("PIN_NOT_SET", "Set up your PIN first");
		}
		refuseUnless(pinMatches(pin, request.currentPin()), pin);
		save(pin, request.newPin(), AuditAction.PIN_CHANGED);
	}

	private PinCredential find(Long userId) {
		PinCredential pin = pins.findForUpdate(userId).orElseThrow(CardService::noCard);
		if (pin.isLocked()) {
			throw new PinLockedException();
		}
		return pin;
	}

	private boolean pinMatches(PinCredential pin, String typedPin) {
		return pinEncoder.matches(fingerprints.ofPin(pin.getCard().getUserId(), typedPin), pin.getPinHash());
	}

	private void refuseUnless(boolean everythingMatches, PinCredential pin) {
		if (everythingMatches) {
			return;
		}
		pin.recordFailure();
		events.publishEvent(new AuditEvent(pin.getCard().getUserId(), AuditAction.PIN_REFUSED, "CARD",
				pin.getCard().getId(), AuditOutcome.FAILURE, pin.isLocked() ? "PIN locked" : null));
		if (pin.isLocked()) {
			throw new PinLockedException();
		}
		throw new PinRefusedException("The details do not match. Tries left: " + pin.getAttemptsLeft());
	}

	private void save(PinCredential pin, String newPin, AuditAction action) {
		Card card = pin.getCard();
		pin.changeTo(pinEncoder.encode(fingerprints.ofPin(card.getUserId(), newPin)));
		events.publishEvent(AuditEvent.success(card.getUserId(), action, "CARD", card.getId()));
	}

	private static void checkNewPin(String newPin, String confirmPin, String oldPin) {
		if (!newPin.equals(confirmPin)) {
			throw new InvalidFieldException("confirmPin", "The two PINs are not the same");
		}
		if (newPin.equals(oldPin)) {
			throw new InvalidFieldException("newPin", "Choose a PIN that is different from the old one");
		}
		if (!PinRules.isStrong(newPin)) {
			throw new InvalidFieldException("newPin", "This PIN is easy to guess. Avoid 1111 or 1234");
		}
	}
}
