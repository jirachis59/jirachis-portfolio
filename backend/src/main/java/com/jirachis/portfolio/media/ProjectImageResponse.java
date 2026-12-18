package com.jirachis.portfolio.media;

import java.util.UUID;

public record ProjectImageResponse(
        UUID id,
        UUID projectId,
        String originalFilename,
        String contentType,
        long fileSize,
        String altText,
        int sortOrder,
        String url
) {
    static ProjectImageResponse from(ProjectImage image) {
        return new ProjectImageResponse(
                image.getId(),
                image.getProject().getId(),
                image.getOriginalFilename(),
                image.getContentType(),
                image.getFileSize(),
                image.getAltText(),
                image.getSortOrder(),
                "/api/v1/public/project-images/" + image.getId()
        );
    }
}