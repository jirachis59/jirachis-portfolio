package com.jirachis.portfolio.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactMessageRequest(
	@NotBlank @Size(max = 160) String senderName,
	@NotBlank @Email @Size(max = 255) String senderEmail,
	@Size(max = 255) String subject,
	@NotBlank @Size(min = 10, max = 5000) String message
) {
}
