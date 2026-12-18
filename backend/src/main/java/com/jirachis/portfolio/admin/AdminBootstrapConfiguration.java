package com.jirachis.portfolio.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfiguration {

	private static final Logger logger = LoggerFactory.getLogger(AdminBootstrapConfiguration.class);

	@Bean
	CommandLineRunner bootstrapAdministrator(
		AdministratorRepository administrators,
		PasswordEncoder passwordEncoder,
		@Value("${admin.bootstrap.email}") String email,
		@Value("${admin.bootstrap.password}") String password,
		@Value("${admin.bootstrap.display-name}") String displayName
	) {
		return args -> {
			if (email.isBlank() && password.isBlank()) {
				logger.info("Administrator bootstrap is not configured; set ADMIN_BOOTSTRAP_EMAIL and ADMIN_BOOTSTRAP_PASSWORD.");
				return;
			}
			if (email.isBlank() || password.isBlank()) {
				throw new IllegalStateException("Set both ADMIN_BOOTSTRAP_EMAIL and ADMIN_BOOTSTRAP_PASSWORD.");
			}
			if (password.length() < 12 || password.length() > 72) {
				throw new IllegalStateException("ADMIN_BOOTSTRAP_PASSWORD must be between 12 and 72 characters.");
			}

			if (administrators.findByEmailIgnoreCase(email.trim()).isEmpty()) {
				administrators.save(new Administrator(
					email.trim(),
					passwordEncoder.encode(password),
					displayName.trim()
				));
				logger.info("Created initial administrator account for {}", email.trim());
			}
		};
	}
}
