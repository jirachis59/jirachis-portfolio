package com.jirachis.portfolio.activity;

import com.jirachis.portfolio.admin.AdministratorRepository;
import com.jirachis.portfolio.admin.Administrator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ActivityService {

	private final ActivityLogRepository activityLogs;
	private final AdministratorRepository administrators;

	public ActivityService(ActivityLogRepository activityLogs, AdministratorRepository administrators) {
		this.activityLogs = activityLogs;
		this.administrators = administrators;
	}

	public void record(String action, String entityType, UUID entityId, Map<String, String> details) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		var administrator = authentication == null || !authentication.isAuthenticated()
			? null
			: administrators.findByEmailIgnoreCase(authentication.getName()).orElse(null);
		recordForAdministrator(administrator, action, entityType, entityId, details);
	}

	public void recordForAdministrator(Administrator administrator, String action, String entityType,
									   UUID entityId, Map<String, String> details) {
		activityLogs.save(new ActivityLog(administrator, action, entityType, entityId, details));
	}

	@Transactional(readOnly = true)
	public Page<ActivityLogResponse> list(int page, int size) {
		return activityLogs.findAll(PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"))))
			.map(ActivityLogResponse::from);
	}
}
