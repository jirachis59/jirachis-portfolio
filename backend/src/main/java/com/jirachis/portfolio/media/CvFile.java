package com.jirachis.portfolio.media;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cv_files")
public class CvFile {

	@Id
	@UuidGenerator
	private UUID id;

	@Column(name = "storage_key", nullable = false, length = 500)
	private String storageKey;

	@Column(name = "original_filename", nullable = false, length = 255)
	private String originalFilename;

	@Column(name = "content_type", nullable = false, length = 100)
	private String contentType;

	@Column(name = "file_size", nullable = false)
	private long fileSize;

	@Column(nullable = false)
	private boolean active = true;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected CvFile() {
	}

	public CvFile(String storageKey, String originalFilename, String contentType, long fileSize) {
		this.storageKey = storageKey;
		this.originalFilename = originalFilename;
		this.contentType = contentType;
		this.fileSize = fileSize;
	}

	@PrePersist
	void initializeTimestamp() { createdAt = Instant.now(); }

	public UUID getId() { return id; }
	public String getStorageKey() { return storageKey; }
	public String getOriginalFilename() { return originalFilename; }
	public String getContentType() { return contentType; }
	public long getFileSize() { return fileSize; }
	public boolean isActive() { return active; }
	public Instant getCreatedAt() { return createdAt; }
	public void deactivate() { active = false; }
}
