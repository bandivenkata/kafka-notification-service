package com.venkata.notification.repository;

import com.venkata.notification.model.Notification;
import com.venkata.notification.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findByEventId(String eventId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByUserId(String userId);
    List<Notification> findByStatusAndRetryCountLessThan(NotificationStatus status, int maxRetries);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.status = :status")
    long countByStatus(NotificationStatus status);
}
