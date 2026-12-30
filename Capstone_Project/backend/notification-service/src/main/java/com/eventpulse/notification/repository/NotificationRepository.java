package com.eventpulse.notification.repository;

import com.eventpulse.notification.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    List<NotificationLog> findTop100ByOrderByCreatedAtDesc();
}
