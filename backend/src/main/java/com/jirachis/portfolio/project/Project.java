package com.jirachis.portfolio.project;

import com.jirachis.portfolio.content.Skill;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "projects")
public class Project {

	@Id
	@UuidGenerator
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	private ProjectCategory category;

	@ManyToMany
	@JoinTable(
		name = "project_skills",
		joinColumns = @JoinColumn(name = "project_id"),
		inverseJoinColumns = @JoinColumn(name = "skill_id")
	)
	private Set<Skill> skills = new LinkedHashSet<>();

	@Column(nullable = false, length = 180)
	private String title;

	@Column(nullable = false, unique = true, length = 200)
	private String slug;

	@Column(length = 500)
	private String summary;

	@Column(columnDefinition = "text")
	private String description;

	@Column(name = "live_url", length = 500)
	private String liveUrl;

	@Column(name = "repository_url", length = 500)
	private String repositoryUrl;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ProjectStatus status = ProjectStatus.DRAFT;

	@Column(nullable = false)
	private boolean featured;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	@Column(name = "published_at")
	private Instant publishedAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Project() {
	}

	public Project(
		String title,
		String slug,
		String summary,
		String description,
		String liveUrl,
		String repositoryUrl,
		ProjectCategory category,
		Set<Skill> skills
	) {
		update(title, slug, summary, description, liveUrl, repositoryUrl, category, skills);
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public ProjectCategory getCategory() {
		return category;
	}
	public Set<Skill> getSkills() {
		return Set.copyOf(skills);
	}

	public String getTitle() {
		return title;
	}

	public String getSlug() {
		return slug;
	}

	public String getSummary() {
		return summary;
	}

	public String getDescription() {
		return description;
	}

	public String getLiveUrl() {
		return liveUrl;
	}

	public String getRepositoryUrl() {
		return repositoryUrl;
	}

	public ProjectStatus getStatus() {
		return status;
	}

	public boolean isFeatured() {
		return featured;
	}

	public int getSortOrder() {
		return sortOrder;
	}

	public Instant getPublishedAt() {
		return publishedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void update(
		String title,
		String slug,
		String summary,
		String description,
		String liveUrl,
		String repositoryUrl,
		ProjectCategory category,
		Set<Skill> skills
	) {
		this.title = title;
		this.slug = slug;
		this.summary = summary;
		this.description = description;
		this.liveUrl = liveUrl;
		this.repositoryUrl = repositoryUrl;
		this.category = category;
		this.skills.clear();
		this.skills.addAll(skills);
	}

	public void setStatus(ProjectStatus status) {
		this.status = status;
		this.publishedAt = status == ProjectStatus.PUBLISHED
			? (publishedAt == null ? Instant.now() : publishedAt)
			: null;
	}

	public void setFeatured(boolean featured) {
		this.featured = featured;
	}

	public void setSortOrder(int sortOrder) {
		this.sortOrder = sortOrder;
	}
}
