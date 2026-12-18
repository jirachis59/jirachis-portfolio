package com.jirachis.portfolio.media;

import com.jirachis.portfolio.activity.ActivityService;
import com.jirachis.portfolio.content.Profile;
import com.jirachis.portfolio.content.ProfileRepository;
import com.jirachis.portfolio.project.Project;
import com.jirachis.portfolio.project.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Transactional
public class MediaService {

	private final ProjectImageRepository images;
	private final CvFileRepository cvFiles;
	private final ProjectRepository projects;
	private final ProfileRepository profiles;
	private final ActivityService activity;
	private final Path storageRoot;
	private final long maximumBytes;

	public MediaService(
		ProjectImageRepository images,
		CvFileRepository cvFiles,
		ProjectRepository projects,
		ProfileRepository profiles,
		ActivityService activity,
		@Value("${app.storage.location}") String storageLocation,
		@Value("${app.storage.max-file-bytes}") long maximumBytes
	) {
		this.images = images;
		this.cvFiles = cvFiles;
		this.projects = projects;
		this.profiles = profiles;
		this.activity = activity;
		this.storageRoot = Paths.get(storageLocation).toAbsolutePath().normalize();
		this.maximumBytes = maximumBytes;
	}

	public ProjectImageResponse uploadProjectImage(
		UUID projectId,
		MultipartFile file,
		String altText,
		int sortOrder
	) {
		Project project = projects.findById(projectId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found."));
		StoredUpload stored = validateAndStore(file, false);
		try {
			ProjectImage image = images.save(new ProjectImage(project, stored.storageKey(),
				sanitizeFilename(file.getOriginalFilename()), stored.contentType(), stored.bytes().length,
				altText, sortOrder));
			activity.record("PROJECT_IMAGE_UPLOADED", "project_image", image.getId(),
				java.util.Map.of("projectId", projectId.toString()));
			return ProjectImageResponse.from(image);
		} catch (RuntimeException exception) {
			deleteStored(stored.storageKey());
			throw exception;
		}
	}

	@Transactional(readOnly = true)
	public ProjectImageResponse publicImageMetadata(UUID imageId) {
		return ProjectImageResponse.from(findPublicImage(imageId));
	}

	@Transactional(readOnly = true)
	public java.util.List<ProjectImageResponse> projectImages(UUID projectId) {
		if (!projects.existsById(projectId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found.");
		}
		return images.findByProjectIdOrderBySortOrderAsc(projectId).stream()
			.map(ProjectImageResponse::from).toList();
	}

	public void deleteProjectImages(UUID projectId) {
		for (ProjectImage image : images.findByProjectIdOrderBySortOrderAsc(projectId)) {
			deleteProjectImage(image.getId());
		}
	}

	@Transactional(readOnly = true)
	public byte[] publicImageBytes(UUID imageId) {
		return readStored(findPublicImage(imageId).getStorageKey());
	}

	public void deleteProjectImage(UUID imageId) {
		ProjectImage image = images.findById(imageId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project image not found."));
		String storageKey = image.getStorageKey();
		images.delete(image);
		deleteStored(storageKey);
		activity.record("PROJECT_IMAGE_DELETED", "project_image", imageId, java.util.Map.of());
	}

	public CvResponse replaceCv(MultipartFile file) {
		StoredUpload stored = validateAndStore(file, true);
		try {
			cvFiles.findByActiveTrue().forEach(CvFile::deactivate);
			CvFile cv = cvFiles.save(new CvFile(stored.storageKey(),
				sanitizeFilename(file.getOriginalFilename()), stored.contentType(), stored.bytes().length));
			profiles.findAll().stream().findFirst().ifPresent(profile -> {
				profile.setCvFileId(cv.getId());
				profiles.save(profile);
			});
			activity.record("CV_REPLACED", "cv_file", cv.getId(), java.util.Map.of());
			return CvResponse.from(cv);
		} catch (RuntimeException exception) {
			deleteStored(stored.storageKey());
			throw exception;
		}
	}

	@Transactional(readOnly = true)
	public CvResponse currentCvMetadata() {
		return cvFiles.findFirstByActiveTrueOrderByCreatedAtDesc()
			.map(CvResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CV is not available."));
	}

	@Transactional(readOnly = true)
	public byte[] currentCvBytes() {
		CvFile cv = cvFiles.findFirstByActiveTrueOrderByCreatedAtDesc()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CV is not available."));
		return readStored(cv.getStorageKey());
	}

	public void deleteCurrentCv() {
		CvFile cv = cvFiles.findFirstByActiveTrueOrderByCreatedAtDesc()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CV is not available."));
		cv.deactivate();
		profiles.findAll().stream()
			.filter(profile -> cv.getId().equals(profile.getCvFileId()))
			.forEach(profile -> {
				profile.setCvFileId(null);
				profiles.save(profile);
			});
		deleteStored(cv.getStorageKey());
		activity.record("CV_DELETED", "cv_file", cv.getId(), java.util.Map.of());
	}

	public CvResponse currentCvMetadataForAdmin() {
		return cvFiles.findFirstByActiveTrueOrderByCreatedAtDesc()
			.map(CvResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CV is not available."));
	}

	public ProfileImageResponse uploadProfileImage(MultipartFile file) {
		Profile profile = profiles.findAll().stream().findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
		StoredUpload stored = validateAndStore(file, false);
		String previousKey = profile.getProfileImageStorageKey();
		try {
			profile.setProfileImage(stored.storageKey(), stored.contentType(), (long) stored.bytes().length);
			profiles.save(profile);
			activity.record("PROFILE_IMAGE_REPLACED", "profile", profile.getId(), java.util.Map.of());
			if (previousKey != null) {
				deleteStored(previousKey);
			}
			return new ProfileImageResponse("/api/v1/public/profile-image", stored.contentType(),
				stored.bytes().length);
		} catch (RuntimeException exception) {
			deleteStored(stored.storageKey());
			throw exception;
		}
	}

	@Transactional(readOnly = true)
	public byte[] profileImageBytes() {
		Profile profile = profiles.findAll().stream().findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
		if (profile.getProfileImageStorageKey() == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile image is not available.");
		}
		return readStored(profile.getProfileImageStorageKey());
	}

	@Transactional(readOnly = true)
	public String profileImageContentType() {
		Profile profile = profiles.findAll().stream().findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
		if (profile.getProfileImageContentType() == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile image is not available.");
		}
		return profile.getProfileImageContentType();
	}

	public void deleteProfileImage() {
		Profile profile = profiles.findAll().stream().findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
		String previousKey = profile.getProfileImageStorageKey();
		if (previousKey == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile image is not available.");
		}
		profile.setProfileImage(null, null, null);
		profiles.save(profile);
		deleteStored(previousKey);
		activity.record("PROFILE_IMAGE_DELETED", "profile", profile.getId(), java.util.Map.of());
	}

	@Transactional(readOnly = true)
	public java.util.List<ProjectImageResponse> publicProjectImages(UUID projectId) {
		Project project = projects.findById(projectId)
			.filter(value -> value.getStatus() == com.jirachis.portfolio.project.ProjectStatus.PUBLISHED)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found."));
		return images.findByProjectIdOrderBySortOrderAsc(project.getId()).stream()
			.map(ProjectImageResponse::from)
			.toList();
	}

	private StoredUpload validateAndStore(MultipartFile file, boolean pdfOnly) {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An upload file is required.");
		}
		if (file.getSize() > maximumBytes) {
			throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "The uploaded file exceeds the configured size limit.");
		}
		try {
			byte[] bytes = file.getBytes();
			String extension;
			String contentType;
			if (pdfOnly && isPdf(bytes)) {
				extension = ".pdf";
				contentType = "application/pdf";
			} else if (!pdfOnly && isPng(bytes)) {
				extension = ".png";
				contentType = "image/png";
			} else if (!pdfOnly && isJpeg(bytes)) {
				extension = ".jpg";
				contentType = "image/jpeg";
			} else if (!pdfOnly && isWebp(bytes)) {
				extension = ".webp";
				contentType = "image/webp";
			} else {
				throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
					pdfOnly ? "Only PDF documents are accepted." : "Only PNG, JPEG, or WebP images are accepted.");
			}

			String key = UUID.randomUUID() + extension;
			Path destination = resolveStoragePath(key);
			Files.createDirectories(storageRoot);
			Files.write(destination, bytes);
			return new StoredUpload(key, contentType, bytes);
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The upload could not be stored.", exception);
		}
	}

	private byte[] readStored(String storageKey) {
		try {
			return Files.readAllBytes(resolveStoragePath(storageKey));
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The stored file could not be read.", exception);
		}
	}

	private void deleteStored(String storageKey) {
		try {
			Files.deleteIfExists(resolveStoragePath(storageKey));
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The stored file could not be deleted.", exception);
		}
	}

	private Path resolveStoragePath(String storageKey) {
		Path path = storageRoot.resolve(storageKey).normalize();
		if (!path.startsWith(storageRoot)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid storage key.");
		}
		return path;
	}

	private ProjectImage findPublicImage(UUID imageId) {
		ProjectImage image = images.findById(imageId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project image not found."));
		if (image.getProject().getStatus() != com.jirachis.portfolio.project.ProjectStatus.PUBLISHED) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project image not found.");
		}
		return image;
	}

	private static boolean isPdf(byte[] bytes) {
		return bytes.length >= 5 && bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D' && bytes[3] == 'F' && bytes[4] == '-';
	}

	private static boolean isPng(byte[] bytes) {
		byte[] signature = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};
		if (bytes.length < signature.length) return false;
		for (int index = 0; index < signature.length; index++) {
			if (bytes[index] != signature[index]) return false;
		}
		return true;
	}

	private static boolean isJpeg(byte[] bytes) {
		return bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8
			&& (bytes[2] & 0xff) == 0xff;
	}

	private static boolean isWebp(byte[] bytes) {
		return bytes.length >= 12 && "RIFF".equals(new String(bytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII))
			&& "WEBP".equals(new String(bytes, 8, 4, java.nio.charset.StandardCharsets.US_ASCII));
	}

	private static String sanitizeFilename(String filename) {
		if (!StringUtils.hasText(filename)) return "upload";
		String basename = filename.replace('\\', '/');
		basename = basename.substring(basename.lastIndexOf('/') + 1)
			.replaceAll("[\\p{Cntrl}]", "")
			.trim();
		return basename.isBlank() ? "upload" : basename.substring(0, Math.min(255, basename.length()));
	}

	private record StoredUpload(String storageKey, String contentType, byte[] bytes) {
	}
}
