package com.jirachis.portfolio.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "website_settings")
public class WebsiteSetting {

	@Id
	@Column(name = "setting_key", length = 120)
	private String key;

	@Column(name = "setting_value", columnDefinition = "text")
	private String value;

	@Column(length = 255)
	private String description;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected WebsiteSetting() {
	}

	public WebsiteSetting(String key, String value, String description) {
		this.key = key;
		this.value = value;
		this.description = description;
	}

	@PrePersist
	@PreUpdate
	void updateTimestamp() {
		updatedAt = Instant.now();
	}

	public String getKey() { return key; }
	public String getValue() { return value; }
	public String getDescription() { return description; }

	public void update(String value, String description) {
		this.value = value;
		this.description = description;
	}
}
