package com.jirachis.portfolio.content;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.common.SlugGenerator;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ContentService {

	private final ProfileRepository profiles;
	private final SkillRepository skills;
	private final EducationRepository education;
	private final ExperienceRepository experiences;
	private final ActivityService activity;

	public ContentService(ProfileRepository profiles, SkillRepository skills,
						  EducationRepository education, ExperienceRepository experiences,
						  ActivityService activity) {
		this.profiles = profiles;
		this.skills = skills;
		this.education = education;
		this.experiences = experiences;
		this.activity = activity;
	}

	@Transactional(readOnly = true)
	public ProfileResponse publicProfile() {
		return profiles.findAll().stream().findFirst().map(ProfileResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
	}

	public ProfileResponse saveProfile(ProfileRequest request) {
		Profile profile = profiles.findAll().stream().findFirst().orElseGet(Profile::new);
		profile.update(request);
		Profile saved = profiles.save(profile);
		activity.record("PROFILE_UPDATED", "profile", saved.getId(), Map.of());
		return ProfileResponse.from(saved);
	}

	@Transactional(readOnly = true)
	public List<SkillResponse> skills() {
		return skills.findAll(Sort.by("sortOrder").ascending().and(Sort.by("name").ascending()))
			.stream().map(SkillResponse::from).toList();
	}

	public SkillResponse createSkill(SkillRequest request) {
		String slug = SlugGenerator.from(request.slug() == null || request.slug().isBlank()
			? request.name() : request.slug());
		if (skills.existsBySlug(slug)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A skill with this slug already exists.");
		}
		Skill skill = skills.save(new Skill(request.name(), slug, request.category(),
			request.proficiency(), request.sortOrder()));
		activity.record("SKILL_CREATED", "skill", skill.getId(), Map.of("name", skill.getName()));
		return SkillResponse.from(skill);
	}

	public SkillResponse updateSkill(UUID id, SkillRequest request) {
		Skill skill = skills.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
		String slug = SlugGenerator.from(request.slug() == null || request.slug().isBlank()
			? request.name() : request.slug());
		if (!skill.getSlug().equals(slug) && skills.existsBySlug(slug)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A skill with this slug already exists.");
		}
		skill.update(request.name(), slug, request.category(), request.proficiency(), request.sortOrder());
		activity.record("SKILL_UPDATED", "skill", skill.getId(), Map.of("name", skill.getName()));
		return SkillResponse.from(skill);
	}

	public void deleteSkill(UUID id) {
		if (!skills.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found.");
		}
		skills.deleteById(id);
		activity.record("SKILL_DELETED", "skill", id, Map.of());
	}

	@Transactional(readOnly = true)
	public List<EducationResponse> education() {
		return education.findAll(Sort.by("sortOrder").ascending().and(Sort.by("startDate").descending()))
			.stream().map(EducationResponse::from).toList();
	}

	public EducationResponse createEducation(EducationRequest request) {
		validateDates(request.startDate(), request.endDate(), false);
		Education entry = education.save(new Education(request));
		activity.record("EDUCATION_CREATED", "education", entry.getId(), Map.of("institution", entry.getInstitution()));
		return EducationResponse.from(entry);
	}

	public EducationResponse updateEducation(UUID id, EducationRequest request) {
		Education entry = education.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Education entry not found."));
		validateDates(request.startDate(), request.endDate(), false);
		entry.update(request);
		activity.record("EDUCATION_UPDATED", "education", entry.getId(), Map.of("institution", entry.getInstitution()));
		return EducationResponse.from(entry);
	}

	public void deleteEducation(UUID id) {
		if (!education.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Education entry not found.");
		}
		education.deleteById(id);
		activity.record("EDUCATION_DELETED", "education", id, Map.of());
	}

	@Transactional(readOnly = true)
	public List<ExperienceResponse> experiences() {
		return experiences.findAll(Sort.by("sortOrder").ascending().and(Sort.by("startDate").descending()))
			.stream().map(ExperienceResponse::from).toList();
	}

	public ExperienceResponse createExperience(ExperienceRequest request) {
		validateDates(request.startDate(), request.endDate(), request.currentPosition());
		ProfessionalExperience entry = experiences.save(new ProfessionalExperience(request));
		activity.record("EXPERIENCE_CREATED", "experience", entry.getId(), Map.of("organization", entry.getOrganization()));
		return ExperienceResponse.from(entry);
	}

	public ExperienceResponse updateExperience(UUID id, ExperienceRequest request) {
		ProfessionalExperience entry = experiences.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experience entry not found."));
		validateDates(request.startDate(), request.endDate(), request.currentPosition());
		entry.update(request);
		activity.record("EXPERIENCE_UPDATED", "experience", entry.getId(), Map.of("organization", entry.getOrganization()));
		return ExperienceResponse.from(entry);
	}

	public void deleteExperience(UUID id) {
		if (!experiences.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Experience entry not found.");
		}
		experiences.deleteById(id);
		activity.record("EXPERIENCE_DELETED", "experience", id, Map.of());
	}

	private static void validateDates(java.time.LocalDate start, java.time.LocalDate end, boolean current) {
		if (start != null && end != null && end.isBefore(start)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date cannot be before start date.");
		}
		if (current && end != null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current experience cannot have an end date.");
		}
	}
}
