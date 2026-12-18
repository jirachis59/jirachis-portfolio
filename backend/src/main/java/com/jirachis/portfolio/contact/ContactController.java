package com.jirachis.portfolio.contact;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1")
public class ContactController {

	private final ContactService contacts;

	public ContactController(ContactService contacts) {
		this.contacts = contacts;
	}

	@PostMapping("/public/contact")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public Map<String, String> submit(@Valid @RequestBody ContactMessageRequest request, HttpServletRequest servletRequest) {
		contacts.submit(request, servletRequest.getRemoteAddr());
		return Map.of("message", "Your message has been received.");
	}

	@GetMapping("/admin/contact-messages")
	public Page<ContactMessageResponse> inbox(
		@RequestParam(required = false) ContactMessageStatus status,
		@RequestParam(defaultValue = "0") @Min(0) int page,
		@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
	) {
		return contacts.inbox(status, page, size);
	}

	@PatchMapping("/admin/contact-messages/{id}/status")
	public ContactMessageResponse updateStatus(
		@PathVariable UUID id,
		@Valid @RequestBody ContactStatusRequest request
	) {
		return contacts.updateStatus(id, request.status());
	}

	@DeleteMapping("/admin/contact-messages/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id) {
		contacts.delete(id);
	}

	public record ContactStatusRequest(@NotNull ContactMessageStatus status) {
	}
}
