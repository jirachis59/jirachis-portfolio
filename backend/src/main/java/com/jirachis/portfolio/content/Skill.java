package com.jirachis.portfolio.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "skills")
public class Skill extends TimestampedEntity {

	@Column(nullable = false, unique = true, length = 120)
	private String name;

	@Column(nullable = false, unique = true, length = 140)
	private String slug;

	@Column(length = 120)
	private String category;

	@Column(length = 30)
	private String proficiency;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	protected Skill() {
	}

	public Skill(String name, String slug, String category, String proficiency, int sortOrder) {
		update(name, slug, category, proficiency, sortOrder);
	}

	public void update(String name, String slug, String category, String proficiency, int sortOrder) {
		this.name = name.trim();
		this.slug = slug;
		this.category = category;
		this.proficiency = proficiency;
		this.sortOrder = sortOrder;
	}

	public String getName() { return name; }
	public String getSlug() { return slug; }
	public String getCategory() { return category; }
	public String getProficiency() { return proficiency; }
	public int getSortOrder() { return sortOrder; }
}
