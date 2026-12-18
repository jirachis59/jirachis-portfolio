package com.jirachis.portfolio.admin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AdministratorRepository extends JpaRepository<Administrator, UUID> {
	Optional<Administrator> findByEmailIgnoreCase(String email);
}
