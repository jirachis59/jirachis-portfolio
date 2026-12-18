package com.jirachis.portfolio.settings;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SettingRequest(
	@NotBlank @Size(max = 120) String key,
	@Size(max = 5000) String value,
	@Size(max = 255) String description
) {
}
