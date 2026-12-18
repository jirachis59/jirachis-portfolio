package com.jirachis.portfolio.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "profiles")
public class Profile extends TimestampedEntity {

	@Column(name = "full_name", nullable = false, length = 160)
	private String fullName;

	@Column(nullable = false, length = 255)
	private String headline;

	@Column(columnDefinition = "text")
	private String summary;

	@Column(length = 255)
	private String email;

	@Column(length = 50)
	private String phone;

	@Column(length = 160)
	private String location;

	@Column(name = "github_url", length = 500)
	private String githubUrl;

	@Column(name = "linkedin_url", length = 500)
	private String linkedinUrl;

	@Column(name = "profile_image_storage_key", length = 500)
	private String profileImageStorageKey;

	@Column(name = "profile_image_content_type", length = 100)
	private String profileImageContentType;

	@Column(name = "profile_image_file_size")
	private Long profileImageFileSize;

	@Column(name = "cv_file_id")
	private UUID cvFileId;

	protected Profile() {
	}

	public void update(ProfileRequest request) {
		fullName = request.fullName().trim();
		headline = request.headline().trim();
		summary = request.summary();
		email = request.email();
		phone = request.phone();
		location = request.location();
		githubUrl = request.githubUrl();
		linkedinUrl = request.linkedinUrl();
	}

	public String getFullName() { return fullName; }
	public String getHeadline() { return headline; }
	public String getSummary() { return summary; }
	public String getEmail() { return email; }
	public String getPhone() { return phone; }
	public String getLocation() { return location; }
	public String getGithubUrl() { return githubUrl; }
	public String getLinkedinUrl() { return linkedinUrl; }
	public String getProfileImageStorageKey() { return profileImageStorageKey; }
	public String getProfileImageContentType() { return profileImageContentType; }
	public Long getProfileImageFileSize() { return profileImageFileSize; }
	public UUID getCvFileId() { return cvFileId; }
	public void setCvFileId(UUID cvFileId) { this.cvFileId = cvFileId; }
	public void setProfileImage(String storageKey, String contentType, Long fileSize) {
		this.profileImageStorageKey = storageKey;
		this.profileImageContentType = contentType;
		this.profileImageFileSize = fileSize;
	}
}
