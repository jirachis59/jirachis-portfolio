package com.jirachis.portfolio.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "professional_experience")
public class ProfessionalExperience extends TimestampedEntity {

	@Column(nullable = false, length = 180)
	private String organization;

	@Column(nullable = false, length = 180)
	private String position;

	@Column(length = 160)
	private String location;

	@Column(name = "employment_type", length = 30)
	private String employmentType;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "current_position", nullable = false)
	private boolean currentPosition;

	@Column(columnDefinition = "text")
	private String description;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	protected ProfessionalExperience() {
	}

	public ProfessionalExperience(ExperienceRequest request) {
		update(request);
	}

	public void update(ExperienceRequest request) {
		organization = request.organization().trim();
		position = request.position().trim();
		location = request.location();
		employmentType = request.employmentType();
		startDate = request.startDate();
		endDate = request.currentPosition() ? null : request.endDate();
		currentPosition = request.currentPosition();
		description = request.description();
		sortOrder = request.sortOrder();
	}

	public String getOrganization() { return organization; }
	public String getPosition() { return position; }
	public String getLocation() { return location; }
	public String getEmploymentType() { return employmentType; }
	public LocalDate getStartDate() { return startDate; }
	public LocalDate getEndDate() { return endDate; }
	public boolean isCurrentPosition() { return currentPosition; }
	public String getDescription() { return description; }
	public int getSortOrder() { return sortOrder; }
}
