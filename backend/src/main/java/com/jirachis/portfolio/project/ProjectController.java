package com.jirachis.portfolio.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1")
public class ProjectController {

	private final ProjectService projects;

	public ProjectController(ProjectService projects) {
		this.projects = projects;
	}

	@GetMapping("/public/projects")
	public Page<ProjectResponse> publicProjects(
		@RequestParam(required = false) String q,
		@RequestParam(required = false) String category,
		@RequestParam(required = false) String technology,
		@RequestParam(defaultValue = "0") @Min(0) int page,
		@RequestParam(defaultValue = "12") @Min(1) @Max(100) int size
	) {
		return projects.publicProjects(q, category, technology, page, size);
	}

	@GetMapping("/public/projects/{slug}")
	public ProjectResponse publicProject(@PathVariable String slug) {
		return projects.publicProject(slug);
	}

	@GetMapping("/admin/projects")
	public Page<ProjectResponse> adminProjects(
		@RequestParam(defaultValue = "0") @Min(0) int page,
		@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
	) {
		return projects.adminProjects(page, size);
	}

	@PostMapping("/admin/projects")
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
		return projects.create(request);
	}

	@PutMapping("/admin/projects/{id}")
	public ProjectResponse update(@PathVariable UUID id, @Valid @RequestBody ProjectRequest request) {
		return projects.update(id, request);
	}

	@DeleteMapping("/admin/projects/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id) {
		projects.delete(id);
	}
}
