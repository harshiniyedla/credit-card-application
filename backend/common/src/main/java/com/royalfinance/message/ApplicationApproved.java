package com.royalfinance.message;

import com.royalfinance.enums.CardType;
import java.math.BigDecimal;

/**
 * "Create a card for this customer." Sent by application-service, read by card-service.
 * It carries a fingerprint of the document number, never the number itself.
 */
public record ApplicationApproved(Long applicationId, Long userId, CardType cardType, BigDecimal creditLimitUsd,
		String documentFingerprint) {
}
