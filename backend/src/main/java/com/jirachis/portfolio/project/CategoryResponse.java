package com.jirachis.portfolio.project;

import java.util.UUID;

public record CategoryResponse(UUID id, String name, String slug) {
	public static CategoryResponse from(ProjectCategory category) {
		return new CategoryResponse(category.getId(), category.getName(), category.getSlug());
	}
}
