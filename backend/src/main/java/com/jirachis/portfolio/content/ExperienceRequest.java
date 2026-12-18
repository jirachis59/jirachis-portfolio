package com.jirachis.portfolio.content;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ExperienceRequest(
	@NotBlank @Size(max = 180) String organization,
	@NotBlank @Size(max = 180) String position,
	@Size(max = 160) String location,
	@Size(max = 30) String employmentType,
	LocalDate startDate,
	LocalDate endDate,
	boolean currentPosition,
	@Size(max = 10000) String description,
	int sortOrder
) {
}
