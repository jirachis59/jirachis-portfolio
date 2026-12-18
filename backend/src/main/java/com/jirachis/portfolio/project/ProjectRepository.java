package com.jirachis.portfolio.project;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import com.jirachis.portfolio.project.ProjectStatus;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

	@Query("""
		select distinct p from Project p left join p.category c left join p.skills skill
		where p.status = :status
		  and (:term is null
		    or lower(p.title) like lower(concat('%', :term, '%'))
		    or lower(coalesce(p.summary, '')) like lower(concat('%', :term, '%'))
		    or lower(coalesce(p.description, '')) like lower(concat('%', :term, '%')))
		  and (:categorySlug is null or c.slug = :categorySlug)
		  and (:technology is null or lower(skill.name) like lower(concat('%', :technology, '%')))
		""")
	Page<Project> search(
		@Param("status") ProjectStatus status,
		@Param("term") String term,
		@Param("categorySlug") String categorySlug,
		@Param("technology") String technology,
		Pageable pageable
	);

	Optional<Project> findBySlug(String slug);
	boolean existsBySlug(String slug);
	long countByStatus(ProjectStatus status);
}
