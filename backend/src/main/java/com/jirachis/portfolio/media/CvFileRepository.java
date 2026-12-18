package com.jirachis.portfolio.media;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CvFileRepository extends JpaRepository<CvFile, UUID> {
	Optional<CvFile> findFirstByActiveTrueOrderByCreatedAtDesc();
	List<CvFile> findByActiveTrue();
}
