package com.jirachis.portfolio.media;

import java.time.Instant;
import java.util.UUID;

public record CvResponse(UUID id, String originalFilename, String contentType, long fileSize,
						 Instant uploadedAt, String url) {
	static CvResponse from(CvFile file) {
		return new CvResponse(file.getId(), file.getOriginalFilename(), file.getContentType(), file.getFileSize(),
			file.getCreatedAt(), "/api/v1/public/cv");
	}
}
