package com.jirachis.portfolio.content;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SkillRequest(
	@NotBlank @Size(max = 120) String name,
	@Size(max = 140) String slug,
	@Size(max = 120) String category,
	@Size(max = 30) String proficiency,
	int sortOrder
) {
}
