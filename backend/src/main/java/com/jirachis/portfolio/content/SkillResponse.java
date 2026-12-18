package com.jirachis.portfolio.content;

import java.util.UUID;

public record SkillResponse(UUID id, String name, String slug, String category, String proficiency, int sortOrder) {
	static SkillResponse from(Skill skill) {
		return new SkillResponse(skill.getId(), skill.getName(), skill.getSlug(), skill.getCategory(),
			skill.getProficiency(), skill.getSortOrder());
	}
}
