package com.jirachis.portfolio.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectCategoryRepository extends JpaRepository<ProjectCategory, UUID> {
	Optional<ProjectCategory> findBySlug(String slug);
	boolean existsBySlug(String slug);
}
