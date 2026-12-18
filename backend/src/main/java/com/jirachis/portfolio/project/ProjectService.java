package com.jirachis.portfolio.project;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.common.SlugGenerator;
import com.jirachis.portfolio.content.Skill;
import com.jirachis.portfolio.content.SkillRepository;
import com.jirachis.portfolio.media.MediaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@Transactional
public class ProjectService {

	private final ProjectRepository projects;
	private final ProjectCategoryRepository categories;
	private final ActivityService activity;
	private final SkillRepository skills;
	private final MediaService media;

	public ProjectService(ProjectRepository projects, ProjectCategoryRepository categories,
						  ActivityService activity, SkillRepository skills, MediaService media) {
		this.projects = projects;
		this.categories = categories;
		this.activity = activity;
		this.skills = skills;
		this.media = media;
	}

	@Transactional(readOnly = true)
	public Page<ProjectResponse> publicProjects(String term, String categorySlug, String technology, int page, int size) {
		return projects.search(
			ProjectStatus.PUBLISHED,
			normalize(term),
			normalize(categorySlug),
			normalize(technology),
			PageRequest.of(page, size, Sort.by(
				Sort.Order.desc("featured"),
				Sort.Order.asc("sortOrder"),
				Sort.Order.desc("publishedAt")
			))
		).map(ProjectResponse::from);
	}

	@Transactional(readOnly = true)
	public ProjectResponse publicProject(String slug) {
		return ProjectResponse.from(projects.findBySlug(slug)
			.filter(project -> project.getStatus() == ProjectStatus.PUBLISHED)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found.")));
	}

	@Transactional(readOnly = true)
	public Page<ProjectResponse> adminProjects(int page, int size) {
		return projects.findAll(PageRequest.of(page, size, Sort.by(Sort.Order.desc("updatedAt"))))
			.map(ProjectResponse::from);
	}

	public ProjectResponse create(ProjectRequest request) {
		String slug = resolveSlug(request.slug(), request.title());
		if (projects.existsBySlug(slug)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A project with this slug already exists.");
		}
		Project project = new Project(
			request.title().trim(),
			slug,
			request.summary(),
			request.description(),
			request.liveUrl(),
			request.repositoryUrl(),
			resolveCategory(request.categoryId()),
			resolveSkills(request.skillIds())
		);
		project.setStatus(request.status() == null ? ProjectStatus.DRAFT : request.status());
		project.setFeatured(request.featured());
		project.setSortOrder(request.sortOrder());
		Project saved = projects.save(project);
		activity.record("PROJECT_CREATED", "project", saved.getId(), java.util.Map.of("title", saved.getTitle()));
		return ProjectResponse.from(saved);
	}

	public ProjectResponse update(UUID id, ProjectRequest request) {
		Project project = projects.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found."));
		String slug = resolveSlug(request.slug(), request.title());
		if (!project.getSlug().equals(slug) && projects.existsBySlug(slug)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A project with this slug already exists.");
		}
		project.update(
			request.title().trim(),
			slug,
			request.summary(),
			request.description(),
			request.liveUrl(),
			request.repositoryUrl(),
			resolveCategory(request.categoryId()),
			resolveSkills(request.skillIds())
		);
		if (request.status() != null) {
			project.setStatus(request.status());
		}
		project.setFeatured(request.featured());
		project.setSortOrder(request.sortOrder());
		activity.record("PROJECT_UPDATED", "project", project.getId(), java.util.Map.of("title", project.getTitle()));
		return ProjectResponse.from(project);
	}

	public void delete(UUID id) {
		if (!projects.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found.");
		}
		media.deleteProjectImages(id);
		projects.deleteById(id);
		activity.record("PROJECT_DELETED", "project", id, java.util.Map.of());
	}

	private ProjectCategory resolveCategory(UUID id) {
		if (id == null) {
			return null;
		}
		return categories.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project category not found."));
	}

	private java.util.Set<Skill> resolveSkills(java.util.Set<UUID> ids) {
		if (ids == null || ids.isEmpty()) return java.util.Set.of();
		java.util.List<Skill> found = skills.findAllById(ids);
		if (found.size() != ids.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more selected skills do not exist.");
		}
		return java.util.Set.copyOf(found);
	}

	private static String resolveSlug(String supplied, String title) {
		return SlugGenerator.from(supplied == null || supplied.isBlank() ? title : supplied);
	}

	private static String normalize(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
