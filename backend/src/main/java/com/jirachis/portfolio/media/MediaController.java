package com.jirachis.portfolio.media;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1")
public class MediaController {

	private final MediaService media;

	public MediaController(MediaService media) {
		this.media = media;
	}

	@PostMapping(value = "/admin/projects/{projectId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectImageResponse uploadImage(
		@PathVariable UUID projectId,
		@RequestParam("file") MultipartFile file,
		@RequestParam(required = false) String altText,
		@RequestParam(defaultValue = "0") @Min(0) @Max(10000) int sortOrder
	) {
		return media.uploadProjectImage(projectId, file, altText, sortOrder);
	}

	@GetMapping("/admin/projects/{projectId}/images")
	public List<ProjectImageResponse> projectImages(@PathVariable UUID projectId) {
		return media.projectImages(projectId);
	}

	@GetMapping("/public/project-images/{imageId}")
	public ResponseEntity<byte[]> publicImage(@PathVariable UUID imageId) {
		ProjectImageResponse metadata = media.publicImageMetadata(imageId);
		MediaType type = MediaType.parseMediaType(metadata.contentType());
		return ResponseEntity.ok()
			.contentType(type)
			.cacheControl(CacheControl.noCache())
			.header("X-Content-Type-Options", "nosniff")
			.body(media.publicImageBytes(imageId));
	}

	@GetMapping("/public/projects/{projectId}/images")
	public List<ProjectImageResponse> publicProjectImages(@PathVariable UUID projectId) {
		return media.publicProjectImages(projectId);
	}

	@DeleteMapping("/admin/project-images/{imageId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteImage(@PathVariable UUID imageId) {
		media.deleteProjectImage(imageId);
	}

	@PostMapping(value = "/admin/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public CvResponse replaceCv(@RequestParam("file") MultipartFile file) {
		return media.replaceCv(file);
	}

	@GetMapping("/public/cv")
	public ResponseEntity<byte[]> publicCv() {
		CvResponse metadata = media.currentCvMetadata();
		return ResponseEntity.ok()
			.contentType(MediaType.APPLICATION_PDF)
			.header(HttpHeaders.CONTENT_DISPOSITION,
				ContentDisposition.attachment().filename("Jirachis-Adisu-CV.pdf", StandardCharsets.UTF_8).build().toString())
			.header("X-Content-Type-Options", "nosniff")
			.body(media.currentCvBytes());
	}

	@DeleteMapping("/admin/cv")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteCv() {
		media.deleteCurrentCv();
	}

	@GetMapping("/admin/cv")
	public CvResponse currentCvMetadata() {
		return media.currentCvMetadataForAdmin();
	}

	@PostMapping(value = "/admin/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public ProfileImageResponse uploadProfileImage(@RequestParam("file") MultipartFile file) {
		return media.uploadProfileImage(file);
	}

	@DeleteMapping("/admin/profile-image")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteProfileImage() {
		media.deleteProfileImage();
	}

	@GetMapping("/public/profile-image")
	public ResponseEntity<byte[]> publicProfileImage() {
		return ResponseEntity.ok()
			.contentType(MediaType.parseMediaType(media.profileImageContentType()))
			.cacheControl(CacheControl.noCache())
			.header("X-Content-Type-Options", "nosniff")
			.body(media.profileImageBytes());
	}
}
