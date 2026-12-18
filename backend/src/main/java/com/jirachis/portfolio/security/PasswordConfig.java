package com.jirachis.portfolio.security;

import com.jirachis.portfolio.admin.AdministratorRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService administratorUserDetailsService(AdministratorRepository administrators) {
		return email -> administrators.findByEmailIgnoreCase(email)
			.map(administrator -> User.withUsername(administrator.getEmail())
				.password(administrator.getPasswordHash())
				.roles(administrator.getRole().name())
				.disabled(!administrator.isEnabled())
				.build())
			.orElseThrow(() -> new UsernameNotFoundException("Administrator account not found."));
	}
}
