package com.jirachis.portfolio.contact;

import com.jirachis.portfolio.content.TimestampedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "contact_messages")
public class ContactMessage extends TimestampedEntity {

	@Column(name = "sender_name", nullable = false, length = 160)
	private String senderName;

	@Column(name = "sender_email", nullable = false, length = 255)
	private String senderEmail;

	@Column(length = 255)
	private String subject;

	@Column(nullable = false, columnDefinition = "text")
	private String message;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ContactMessageStatus status = ContactMessageStatus.UNREAD;

	@Column(name = "read_at")
	private Instant readAt;

	@Column(name = "replied_at")
	private Instant repliedAt;

	protected ContactMessage() {
	}

	public ContactMessage(ContactMessageRequest request) {
		senderName = request.senderName().trim();
		senderEmail = request.senderEmail().trim().toLowerCase(java.util.Locale.ROOT);
		subject = request.subject();
		message = request.message().trim();
	}

	public void setStatus(ContactMessageStatus status) {
		this.status = status;
		if (status == ContactMessageStatus.READ && readAt == null) {
			readAt = Instant.now();
		}
		if (status == ContactMessageStatus.REPLIED && repliedAt == null) {
			repliedAt = Instant.now();
			if (readAt == null) readAt = repliedAt;
		}
	}

	public String getSenderName() { return senderName; }
	public String getSenderEmail() { return senderEmail; }
	public String getSubject() { return subject; }
	public String getMessage() { return message; }
	public ContactMessageStatus getStatus() { return status; }
	public Instant getReadAt() { return readAt; }
	public Instant getRepliedAt() { return repliedAt; }
}
