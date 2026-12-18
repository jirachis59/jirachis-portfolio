package com.jirachis.portfolio.content;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ContentController {

	private final ContentService content;

	public ContentController(ContentService content) {
		this.content = content;
	}

	@GetMapping("/public/profile")
	public ProfileResponse publicProfile() {
		return content.publicProfile();
	}

	@GetMapping("/admin/profile")
	public ProfileResponse adminProfile() {
		return content.publicProfile();
	}

	@PutMapping("/admin/profile")
	public ProfileResponse saveProfile(@Valid @RequestBody ProfileRequest request) {
		return content.saveProfile(request);
	}

	@GetMapping("/public/skills")
	public List<SkillResponse> publicSkills() {
		return content.skills();
	}

	@GetMapping("/admin/skills")
	public List<SkillResponse> adminSkills() {
		return content.skills();
	}

	@PostMapping("/admin/skills")
	@ResponseStatus(HttpStatus.CREATED)
	public SkillResponse createSkill(@Valid @RequestBody SkillRequest request) {
		return content.createSkill(request);
	}

	@PutMapping("/admin/skills/{id}")
	public SkillResponse updateSkill(@PathVariable UUID id, @Valid @RequestBody SkillRequest request) {
		return content.updateSkill(id, request);
	}

	@DeleteMapping("/admin/skills/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteSkill(@PathVariable UUID id) {
		content.deleteSkill(id);
	}

	@GetMapping("/public/education")
	public List<EducationResponse> publicEducation() {
		return content.education();
	}

	@GetMapping("/admin/education")
	public List<EducationResponse> adminEducation() {
		return content.education();
	}

	@PostMapping("/admin/education")
	@ResponseStatus(HttpStatus.CREATED)
	public EducationResponse createEducation(@Valid @RequestBody EducationRequest request) {
		return content.createEducation(request);
	}

	@PutMapping("/admin/education/{id}")
	public EducationResponse updateEducation(@PathVariable UUID id, @Valid @RequestBody EducationRequest request) {
		return content.updateEducation(id, request);
	}

	@DeleteMapping("/admin/education/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteEducation(@PathVariable UUID id) {
		content.deleteEducation(id);
	}

	@GetMapping("/public/experience")
	public List<ExperienceResponse> publicExperience() {
		return content.experiences();
	}

	@GetMapping("/admin/experience")
	public List<ExperienceResponse> adminExperience() {
		return content.experiences();
	}

	@PostMapping("/admin/experience")
	@ResponseStatus(HttpStatus.CREATED)
	public ExperienceResponse createExperience(@Valid @RequestBody ExperienceRequest request) {
		return content.createExperience(request);
	}

	@PutMapping("/admin/experience/{id}")
	public ExperienceResponse updateExperience(@PathVariable UUID id, @Valid @RequestBody ExperienceRequest request) {
		return content.updateExperience(id, request);
	}

	@DeleteMapping("/admin/experience/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteExperience(@PathVariable UUID id) {
		content.deleteExperience(id);
	}
}
