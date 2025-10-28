package app.services;

import app.model.ActivityLog;
import app.model.User;
import app.repositories.ActivityLogRepository;
import app.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public void logActivity(
            String action,
            String context,
            boolean isCritical,
            User user) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setAction(action);
        log.setContext(context);
        log.setTimestamp(LocalDateTime.now());
        log.setCritical(isCritical);
        activityLogRepository.save(log);
    }

    public List<ActivityLog> getAllActivityLogs() {
        if (SecurityUtils.isAdmin()) {
            return activityLogRepository.findAll();
        } else {
            Long userId = SecurityUtils.getCurrentUser().getId();
            return activityLogRepository.findByUser_Id(userId);
        }
    }

    public void save(ActivityLog log) {
        activityLogRepository.save(log);
    }

    @Transactional
    public void deleteLogsByUser(Long userId) {
        activityLogRepository.deleteByUser_Id(userId);
    }
}
