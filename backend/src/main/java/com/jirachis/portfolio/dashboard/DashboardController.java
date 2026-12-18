package com.jirachis.portfolio.dashboard;

import com.jirachis.portfolio.admin.AdministratorRepository;
import com.jirachis.portfolio.activity.ActivityLogResponse;
import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.contact.ContactMessageRepository;
import com.jirachis.portfolio.contact.ContactMessageStatus;
import com.jirachis.portfolio.content.EducationRepository;
import com.jirachis.portfolio.content.ExperienceRepository;
import com.jirachis.portfolio.content.SkillRepository;
import com.jirachis.portfolio.project.ProjectRepository;
import com.jirachis.portfolio.project.ProjectStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {

	private final ProjectRepository projects;
	private final ContactMessageRepository contacts;
	private final SkillRepository skills;
	private final EducationRepository education;
	private final ExperienceRepository experience;
	private final AdministratorRepository administrators;
	private final ActivityService activity;

	public DashboardController(ProjectRepository projects, ContactMessageRepository contacts, SkillRepository skills,
							   EducationRepository education, ExperienceRepository experience,
							   AdministratorRepository administrators, ActivityService activity) {
		this.projects = projects;
		this.contacts = contacts;
		this.skills = skills;
		this.education = education;
		this.experience = experience;
		this.administrators = administrators;
		this.activity = activity;
	}

	@GetMapping("/stats")
	public DashboardStats stats() {
		return new DashboardStats(
			projects.count(),
			projects.countByStatus(ProjectStatus.PUBLISHED),
			projects.countByStatus(ProjectStatus.DRAFT),
			contacts.count(),
			contacts.countByStatus(ContactMessageStatus.UNREAD),
			skills.count(),
			education.count(),
			experience.count(),
			administrators.count(),
			activity.list(0, 5).getContent()
		);
	}

	public record DashboardStats(long totalProjects, long publishedProjects, long draftProjects,
								 long totalMessages, long unreadMessages, long totalSkills,
								 long educationEntries, long experienceEntries, long administrators,
								 List<ActivityLogResponse> recentActivity) {
	}
}
