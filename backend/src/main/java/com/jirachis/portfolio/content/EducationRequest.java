package com.jirachis.portfolio.content;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EducationRequest(
	@NotBlank @Size(max = 180) String institution,
	@Size(max = 180) String degree,
	@Size(max = 180) String fieldOfStudy,
	LocalDate startDate,
	LocalDate endDate,
	@Size(max = 10000) String description,
	int sortOrder
) {
}
