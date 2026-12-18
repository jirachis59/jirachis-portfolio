package com.jirachis.portfolio.content;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExperienceRepository extends JpaRepository<ProfessionalExperience, UUID> {
	@Override
	List<ProfessionalExperience> findAll(Sort sort);
}
