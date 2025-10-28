package app.repositories;

import app.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByUser_Id(Long userId);
    void deleteByUser_Id(Long userId);
}
