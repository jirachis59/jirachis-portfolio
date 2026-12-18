package com.jirachis.portfolio.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
	@NotBlank @Size(max = 120) String name,
	@Size(max = 140) String slug
) {
}
