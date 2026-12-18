package com.jirachis.portfolio.content;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface EducationRepository extends JpaRepository<Education, UUID> {
	@Override
	List<Education> findAll(Sort sort);
}
