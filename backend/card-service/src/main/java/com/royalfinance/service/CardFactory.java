package com.royalfinance.service;

import com.royalfinance.entity.Card;
import com.royalfinance.entity.PinCredential;
import com.royalfinance.message.ApplicationApproved;
import com.royalfinance.repository.CardRepository;
import com.royalfinance.security.EncryptionService;
import com.royalfinance.security.FingerprintService;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.stream.Stream;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Factory pattern: the one place that knows how to put a new card and its first-time PIN together. */
@Component
public class CardFactory {

	/** Used when encrypting and decrypting. */
	static final String NUMBER_PURPOSE = "card-number";
	static final String PIN_PURPOSE = "first-time-pin";
	private static final int VALID_YEARS = 5;

	private final CardNumberGenerator numbers;
	private final PinGenerator pins;
	private final CardRepository cards;
	private final EncryptionService encryption;
	private final FingerprintService fingerprints;
	private final PasswordEncoder pinEncoder;

	public CardFactory(CardNumberGenerator numbers, PinGenerator pins, CardRepository cards,
			EncryptionService encryption, FingerprintService fingerprints, PasswordEncoder pinEncoder) {
		this.numbers = numbers;
		this.pins = pins;
		this.cards = cards;
		this.encryption = encryption;
		this.fingerprints = fingerprints;
		this.pinEncoder = pinEncoder;
	}

	public Card createCard(ApplicationApproved approved) {
		LocalDate expiry = LocalDate.now().plusYears(VALID_YEARS).with(TemporalAdjusters.lastDayOfMonth());
		Card card = new Card(approved.applicationId(), approved.userId(), approved.cardType(),
				approved.creditLimitUsd(), expiry, approved.documentFingerprint());

		String number = unusedNumber();
		card.setNumber(fingerprints.ofCardNumber(number), number.substring(number.length() - 4),
				encryption.encrypt(number, NUMBER_PURPOSE));
		return card;
	}

	public PinCredential createFirstPin(Card card) {
		String pin = pins.generate();
		return new PinCredential(card, pinEncoder.encode(fingerprints.ofPin(card.getUserId(), pin)),
				encryption.encrypt(pin, PIN_PURPOSE));
	}

	private String unusedNumber() {
		return Stream.generate(numbers::generate)
				.filter(number -> !cards.existsByCardNumberHash(fingerprints.ofCardNumber(number)))
				.findFirst().orElseThrow();
	}
}
