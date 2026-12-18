package com.jirachis.portfolio.settings;

import com.jirachis.portfolio.activity.ActivityService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SettingsService {

	private final WebsiteSettingRepository settings;
	private final ActivityService activity;

	public SettingsService(WebsiteSettingRepository settings, ActivityService activity) {
		this.settings = settings;
		this.activity = activity;
	}

	@Transactional(readOnly = true)
	public List<SettingResponse> list() {
		return settings.findAll(Sort.by("key").ascending()).stream().map(SettingResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public List<SettingResponse> publicSettings() {
		return settings.findAll(Sort.by("key").ascending()).stream()
			.filter(setting -> setting.getKey().startsWith("public."))
			.map(SettingResponse::from)
			.toList();
	}

	public SettingResponse put(SettingRequest request) {
		WebsiteSetting setting = settings.findById(request.key().trim())
			.orElseGet(() -> new WebsiteSetting(request.key().trim(), request.value(), request.description()));
		setting.update(request.value(), request.description());
		WebsiteSetting saved = settings.save(setting);
		activity.record("SETTING_UPDATED", "website_setting", null, Map.of("key", saved.getKey()));
		return SettingResponse.from(saved);
	}

	public void delete(String key) {
		if (!settings.existsById(key)) {
			throw new org.springframework.web.server.ResponseStatusException(
				org.springframework.http.HttpStatus.NOT_FOUND, "Setting not found.");
		}
		settings.deleteById(key);
		activity.record("SETTING_DELETED", "website_setting", null, Map.of("key", key));
	}
}
