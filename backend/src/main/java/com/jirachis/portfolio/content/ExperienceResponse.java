package com.jirachis.portfolio.content;

import java.time.LocalDate;
import java.util.UUID;

public record ExperienceResponse(UUID id, String organization, String position, String location,
								 String employmentType, LocalDate startDate, LocalDate endDate,
								 boolean currentPosition, String description, int sortOrder) {
	static ExperienceResponse from(ProfessionalExperience experience) {
		return new ExperienceResponse(experience.getId(), experience.getOrganization(), experience.getPosition(),
			experience.getLocation(), experience.getEmploymentType(), experience.getStartDate(),
			experience.getEndDate(), experience.isCurrentPosition(), experience.getDescription(), experience.getSortOrder());
	}
}
