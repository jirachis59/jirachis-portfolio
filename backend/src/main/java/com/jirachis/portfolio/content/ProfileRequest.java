package com.jirachis.portfolio.content;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
	@NotBlank @Size(max = 160) String fullName,
	@NotBlank @Size(max = 255) String headline,
	@Size(max = 10000) String summary,
	@Email @Size(max = 255) String email,
	@Size(max = 50) String phone,
	@Size(max = 160) String location,
	@Size(max = 500) String githubUrl,
	@Size(max = 500) String linkedinUrl
) {
}
