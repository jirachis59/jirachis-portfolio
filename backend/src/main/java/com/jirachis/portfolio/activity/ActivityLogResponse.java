package com.jirachis.portfolio.activity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ActivityLogResponse(UUID id, String administratorEmail, String action, String entityType,
								  UUID entityId, Map<String, String> details, Instant createdAt) {
	static ActivityLogResponse from(ActivityLog log) {
		return new ActivityLogResponse(log.getId(),
			log.getAdministrator() == null ? null : log.getAdministrator().getEmail(),
			log.getAction(), log.getEntityType(), log.getEntityId(), log.getDetails(), log.getCreatedAt());
	}
}
