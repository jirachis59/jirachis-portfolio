package com.jirachis.portfolio.content;

import java.util.UUID;

public record ProfileResponse(
	UUID id,
	String fullName,
	String headline,
	String summary,
	String email,
	String phone,
	String location,
	String githubUrl,
	String linkedinUrl,
	java.util.UUID cvFileId,
	String profileImageUrl
) {
	static ProfileResponse from(Profile profile) {
		return new ProfileResponse(profile.getId(), profile.getFullName(), profile.getHeadline(),
			profile.getSummary(), profile.getEmail(), profile.getPhone(), profile.getLocation(),
			profile.getGithubUrl(), profile.getLinkedinUrl(), profile.getCvFileId(),
			profile.getProfileImageStorageKey() == null ? null : "/api/v1/public/profile-image");
	}
}
