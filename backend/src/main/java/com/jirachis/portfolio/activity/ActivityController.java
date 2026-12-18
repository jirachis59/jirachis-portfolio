package com.jirachis.portfolio.activity;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/admin/activity-logs")
public class ActivityController {

	private final ActivityService activity;

	public ActivityController(ActivityService activity) {
		this.activity = activity;
	}

	@GetMapping
	public Page<ActivityLogResponse> list(
		@RequestParam(defaultValue = "0") @Min(0) int page,
		@RequestParam(defaultValue = "50") @Min(1) @Max(100) int size
	) {
		return activity.list(page, size);
	}
}
