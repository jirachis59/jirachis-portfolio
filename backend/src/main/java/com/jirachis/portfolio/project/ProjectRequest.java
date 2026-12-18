package com.jirachis.portfolio.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;
import java.util.Set;

public record ProjectRequest(
	@NotBlank @Size(max = 180) String title,
	@Size(max = 200) String slug,
	@Size(max = 500) String summary,
	@Size(max = 20000) String description,
	@Size(max = 500) String liveUrl,
	@Size(max = 500) String repositoryUrl,
	UUID categoryId,
	Set<UUID> skillIds,
	ProjectStatus status,
	boolean featured,
	int sortOrder
) {
}
