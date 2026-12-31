package com.royalfinance.service;

import com.royalfinance.dto.CardDetailsResponse;
import com.royalfinance.dto.CardResponse;
import com.royalfinance.entity.Card;
import com.royalfinance.entity.PinCredential;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.exception.ConflictException;
import com.royalfinance.exception.NotFoundException;
import com.royalfinance.message.ApplicationApproved;
import com.royalfinance.repository.CardRepository;
import com.royalfinance.repository.PinCredentialRepository;
import com.royalfinance.security.EncryptionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates cards and shows them to their owner. */
@Service
public class CardService {

	private final CardRepository cards;
	private final PinCredentialRepository pins;
	private final CardFactory cardFactory;
	private final EncryptionService encryption;
	private final ApplicationEventPublisher events;

	public CardService(CardRepository cards, PinCredentialRepository pins, CardFactory cardFactory,
			EncryptionService encryption, ApplicationEventPublisher events) {
		this.cards = cards;
		this.pins = pins;
		this.cardFactory = cardFactory;
		this.encryption = encryption;
		this.events = events;
	}

	/** Kafka may deliver a message twice, so an application that already has a card is left alone. */
	@Transactional
	public void createCard(ApplicationApproved approved) {
		if (cards.existsByApplicationId(approved.applicationId())) {
			return;
		}
		Card card = cards.save(cardFactory.createCard(approved));
		pins.save(cardFactory.createFirstPin(card));
		events.publishEvent(AuditEvent.success(null, AuditAction.CARD_CREATED, "CARD", card.getId()));
	}

	@Transactional(readOnly = true)
	public CardResponse getCard(Long userId) {
		return cards.findByUserId(userId).map(CardResponse::from).orElseThrow(CardService::noCard);
	}

	/** Shows the number and first-time PIN once, then erases them. This stands in for the letter from the bank. */
	@Transactional
	public CardDetailsResponse showDetailsOnce(Long userId) {
		PinCredential pin = pins.findForUpdate(userId).orElseThrow(CardService::noCard);
		Card card = pin.getCard();
		if (card.getPendingNumberEnc() == null || pin.getPendingPinEnc() == null) {
			throw new ConflictException("DETAILS_ALREADY_SHOWN", "Your card details were already shown once");
		}

		CardDetailsResponse details = new CardDetailsResponse(
				encryption.decrypt(card.getPendingNumberEnc(), CardFactory.NUMBER_PURPOSE),
				encryption.decrypt(pin.getPendingPinEnc(), CardFactory.PIN_PURPOSE));
		card.forgetNumber();
		pin.forgetFirstPin();
		events.publishEvent(AuditEvent.success(userId, AuditAction.CARD_DETAILS_VIEWED, "CARD", card.getId()));
		return details;
	}

	static NotFoundException noCard() {
		return new NotFoundException("You do not have a card yet");
	}
}
