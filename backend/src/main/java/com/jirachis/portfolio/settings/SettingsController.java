package com.jirachis.portfolio.settings;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class SettingsController {

	private final SettingsService settings;

	public SettingsController(SettingsService settings) {
		this.settings = settings;
	}

	@GetMapping("/admin/settings")
	public List<SettingResponse> list() {
		return settings.list();
	}

	@GetMapping("/public/settings")
	public List<SettingResponse> publicSettings() {
		return settings.publicSettings();
	}

	@PutMapping("/admin/settings")
	public SettingResponse put(@Valid @RequestBody SettingRequest request) {
		return settings.put(request);
	}

	@DeleteMapping("/admin/settings/{key}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String key) {
		settings.delete(key);
	}
}
