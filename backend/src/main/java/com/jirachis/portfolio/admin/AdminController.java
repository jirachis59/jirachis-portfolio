package com.jirachis.portfolio.admin;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

	private final AdministratorRepository administrators;

	public AdminController(AdministratorRepository administrators) {
		this.administrators = administrators;
	}

	@GetMapping("/me")
	public AdminSummary currentAdministrator(Authentication authentication) {
		Administrator administrator = administrators.findByEmailIgnoreCase(authentication.getName())
			.orElseThrow();
		return new AdminSummary(
			administrator.getId(),
			administrator.getEmail(),
			administrator.getDisplayName(),
			administrator.getRole().name()
		);
	}

	public record AdminSummary(java.util.UUID id, String email, String displayName, String role) {
	}
}
