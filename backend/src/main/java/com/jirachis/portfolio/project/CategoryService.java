package com.jirachis.portfolio.project;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.common.SlugGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {

	private final ProjectCategoryRepository categories;
	private final ActivityService activity;

	public CategoryService(ProjectCategoryRepository categories, ActivityService activity) {
		this.categories = categories;
		this.activity = activity;
	}

	@Transactional(readOnly = true)
	public List<CategoryResponse> publicCategories() {
		return categories.findAll(Sort.by("name").ascending()).stream().map(CategoryResponse::from).toList();
	}

	public CategoryResponse create(CategoryRequest request) {
		String slug = SlugGenerator.from(request.slug() == null || request.slug().isBlank()
			? request.name() : request.slug());
		if (categories.existsBySlug(slug)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this slug already exists.");
		}
		ProjectCategory category = categories.save(new ProjectCategory(request.name().trim(), slug));
		activity.record("CATEGORY_CREATED", "project_category", category.getId(), Map.of("name", category.getName()));
		return CategoryResponse.from(category);
	}

	public CategoryResponse update(UUID id, CategoryRequest request) {
		ProjectCategory category = categories.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));
		String slug = SlugGenerator.from(request.slug() == null || request.slug().isBlank()
			? request.name() : request.slug());
		if (!category.getSlug().equals(slug) && categories.existsBySlug(slug)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this slug already exists.");
		}
		category.update(request.name().trim(), slug);
		activity.record("CATEGORY_UPDATED", "project_category", category.getId(), Map.of("name", category.getName()));
		return CategoryResponse.from(category);
	}

	public void delete(UUID id) {
		if (!categories.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found.");
		}
		categories.deleteById(id);
		activity.record("CATEGORY_DELETED", "project_category", id, Map.of());
	}
}
