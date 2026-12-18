package com.jirachis.portfolio.content;

import java.time.LocalDate;
import java.util.UUID;

public record EducationResponse(UUID id, String institution, String degree, String fieldOfStudy,
								LocalDate startDate, LocalDate endDate, String description, int sortOrder) {
	static EducationResponse from(Education education) {
		return new EducationResponse(education.getId(), education.getInstitution(), education.getDegree(),
			education.getFieldOfStudy(), education.getStartDate(), education.getEndDate(),
			education.getDescription(), education.getSortOrder());
	}
}
