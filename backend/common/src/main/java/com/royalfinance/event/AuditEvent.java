package com.royalfinance.event;

import com.royalfinance.enums.AuditAction;
import com.royalfinance.enums.AuditOutcome;

/**
 * A message saying "this happened". Never put passwords, PINs or card numbers in the details.
 * actorUserId is null when nobody is logged in or the system acted.
 */
public record AuditEvent(Long actorUserId, AuditAction action, String entityType, Long entityId,
		AuditOutcome outcome, String details) {

	/** Something a user did successfully to their own login. */
	public static AuditEvent userSuccess(Long userId, AuditAction action) {
		return success(userId, action, "USER", userId);
	}

	/** Something that worked. userId is null when the system did it. */
	public static AuditEvent success(Long userId, AuditAction action, String entityType, Long entityId) {
		return new AuditEvent(userId, action, entityType, entityId, AuditOutcome.SUCCESS, null);
	}
}
