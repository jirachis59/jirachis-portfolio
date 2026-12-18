package com.jirachis.portfolio.project;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

public record ProjectResponse(
	UUID id,
	String title,
	String slug,
	String summary,
	String description,
	String liveUrl,
	String repositoryUrl,
	ProjectStatus status,
	boolean featured,
	int sortOrder,
	String categoryName,
	String categorySlug,
	Instant publishedAt,
	List<String> skills
) {
	public static ProjectResponse from(Project project) {
		return new ProjectResponse(
			project.getId(),
			project.getTitle(),
			project.getSlug(),
			project.getSummary(),
			project.getDescription(),
			project.getLiveUrl(),
			project.getRepositoryUrl(),
			project.getStatus(),
			project.isFeatured(),
			project.getSortOrder(),
			project.getCategory() == null ? null : project.getCategory().getName(),
			project.getCategory() == null ? null : project.getCategory().getSlug(),
			project.getPublishedAt(),
			project.getSkills().stream().map(skill -> skill.getName()).sorted().toList()
		);
	}
}
