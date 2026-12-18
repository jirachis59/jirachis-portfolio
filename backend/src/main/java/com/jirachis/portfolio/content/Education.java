package com.jirachis.portfolio.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "education")
public class Education extends TimestampedEntity {

	@Column(nullable = false, length = 180)
	private String institution;

	@Column(length = 180)
	private String degree;

	@Column(name = "field_of_study", length = 180)
	private String fieldOfStudy;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(columnDefinition = "text")
	private String description;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	protected Education() {
	}

	public Education(EducationRequest request) {
		update(request);
	}

	public void update(EducationRequest request) {
		institution = request.institution().trim();
		degree = request.degree();
		fieldOfStudy = request.fieldOfStudy();
		startDate = request.startDate();
		endDate = request.endDate();
		description = request.description();
		sortOrder = request.sortOrder();
	}

	public String getInstitution() { return institution; }
	public String getDegree() { return degree; }
	public String getFieldOfStudy() { return fieldOfStudy; }
	public LocalDate getStartDate() { return startDate; }
	public LocalDate getEndDate() { return endDate; }
	public String getDescription() { return description; }
	public int getSortOrder() { return sortOrder; }
}
