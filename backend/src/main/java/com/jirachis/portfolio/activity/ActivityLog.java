package com.jirachis.portfolio.activity;

import com.jirachis.portfolio.admin.Administrator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {

	@Id
	@UuidGenerator
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "administrator_id")
	private Administrator administrator;

	@Column(nullable = false, length = 120)
	private String action;

	@Column(name = "entity_type", length = 120)
	private String entityType;

	@Column(name = "entity_id")
	private UUID entityId;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(columnDefinition = "jsonb")
	private Map<String, String> details;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected ActivityLog() {
	}

	public ActivityLog(Administrator administrator, String action, String entityType,
					   UUID entityId, Map<String, String> details) {
		this.administrator = administrator;
		this.action = action;
		this.entityType = entityType;
		this.entityId = entityId;
		this.details = details;
	}

	@PrePersist
	void initializeTimestamp() {
		createdAt = Instant.now();
	}

	public UUID getId() { return id; }
	public Administrator getAdministrator() { return administrator; }
	public String getAction() { return action; }
	public String getEntityType() { return entityType; }
	public UUID getEntityId() { return entityId; }
	public Map<String, String> getDetails() { return details; }
	public Instant getCreatedAt() { return createdAt; }
}
