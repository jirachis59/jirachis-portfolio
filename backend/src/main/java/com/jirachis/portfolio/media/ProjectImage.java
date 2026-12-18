package com.jirachis.portfolio.media;

import com.jirachis.portfolio.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "project_images")
public class ProjectImage {

	@Id
	@UuidGenerator
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id", nullable = false)
	private Project project;

	@Column(name = "storage_key", nullable = false, length = 500)
	private String storageKey;

	@Column(name = "original_filename", length = 255)
	private String originalFilename;

	@Column(name = "content_type", length = 100)
	private String contentType;

	@Column(name = "file_size")
	private long fileSize;

	@Column(name = "alt_text", length = 255)
	private String altText;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected ProjectImage() {
	}

	public ProjectImage(Project project, String storageKey, String originalFilename,
						String contentType, long fileSize, String altText, int sortOrder) {
		this.project = project;
		this.storageKey = storageKey;
		this.originalFilename = originalFilename;
		this.contentType = contentType;
		this.fileSize = fileSize;
		this.altText = altText;
		this.sortOrder = sortOrder;
	}

	@PrePersist
	void initializeTimestamp() { createdAt = Instant.now(); }

	public UUID getId() { return id; }
	public Project getProject() { return project; }
	public String getStorageKey() { return storageKey; }
	public String getOriginalFilename() { return originalFilename; }
	public String getContentType() { return contentType; }
	public long getFileSize() { return fileSize; }
	public String getAltText() { return altText; }
	public int getSortOrder() { return sortOrder; }
}
