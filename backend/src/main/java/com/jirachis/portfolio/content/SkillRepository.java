package com.jirachis.portfolio.content;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SkillRepository extends JpaRepository<Skill, UUID> {
	boolean existsBySlug(String slug);
}
