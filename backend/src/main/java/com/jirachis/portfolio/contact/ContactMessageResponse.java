package com.jirachis.portfolio.contact;

import java.time.Instant;
import java.util.UUID;

public record ContactMessageResponse(UUID id, String senderName, String senderEmail, String subject,
									 String message, ContactMessageStatus status, Instant createdAt,
									 Instant readAt, Instant repliedAt) {
	static ContactMessageResponse from(ContactMessage contact) {
		return new ContactMessageResponse(contact.getId(), contact.getSenderName(), contact.getSenderEmail(),
			contact.getSubject(), contact.getMessage(), contact.getStatus(), contact.getCreatedAt(),
			contact.getReadAt(), contact.getRepliedAt());
	}
}
