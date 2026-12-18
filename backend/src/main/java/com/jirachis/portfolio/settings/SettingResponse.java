package com.jirachis.portfolio.settings;

public record SettingResponse(String key, String value, String description) {
	static SettingResponse from(WebsiteSetting setting) {
		return new SettingResponse(setting.getKey(), setting.getValue(), setting.getDescription());
	}
}
