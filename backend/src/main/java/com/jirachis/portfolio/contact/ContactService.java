package com.jirachis.portfolio.contact;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.common.RateLimiter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.UUID;
import java.util.Map;

@Service
@Transactional
public class ContactService {

	private final ContactMessageRepository contacts;
	private final RateLimiter rateLimiter;
	private final ActivityService activity;

	public ContactService(ContactMessageRepository contacts, RateLimiter rateLimiter, ActivityService activity) {
		this.contacts = contacts;
		this.rateLimiter = rateLimiter;
		this.activity = activity;
	}

	public UUID submit(ContactMessageRequest request, String clientIp) {
		if (!rateLimiter.allow("contact:" + clientIp, 5, Duration.ofHours(1))) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Message limit reached. Try again later.");
		}
		ContactMessage contact = contacts.save(new ContactMessage(request));
		activity.record("CONTACT_RECEIVED", "contact_message", contact.getId(), Map.of());
		return contact.getId();
	}

	@Transactional(readOnly = true)
	public Page<ContactMessageResponse> inbox(ContactMessageStatus status, int page, int size) {
		PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt")));
		Page<ContactMessage> results = status == null
			? contacts.findAll(pageable)
			: contacts.findByStatus(status, pageable);
		return results.map(ContactMessageResponse::from);
	}

	public ContactMessageResponse updateStatus(UUID id, ContactMessageStatus status) {
		ContactMessage contact = contacts.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact message not found."));
		contact.setStatus(status);
		activity.record("CONTACT_STATUS_UPDATED", "contact_message", id, Map.of("status", status.name()));
		return ContactMessageResponse.from(contact);
	}

	public void delete(UUID id) {
		if (!contacts.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact message not found.");
		}
		contacts.deleteById(id);
		activity.record("CONTACT_DELETED", "contact_message", id, Map.of());
	}
}
