package com.royalfinance.event;

import com.royalfinance.entity.AuditLog;
import com.royalfinance.repository.AuditLogRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Observer pattern: waits for audit events and writes each one to the history. */
@Component
public class AuditEventListener {

	private final AuditLogRepository auditLogs;

	public AuditEventListener(AuditLogRepository auditLogs) {
		this.auditLogs = auditLogs;
	}

	/**
	 * Runs inside the caller's transaction when there is one, so the change and its history
	 * are saved together or not at all.
	 */
	@EventListener
	@Transactional
	public void save(AuditEvent event) {
		auditLogs.save(new AuditLog(event.actorUserId(), event.action(), event.entityType(),
				event.entityId(), event.outcome(), event.details()));
	}
}
