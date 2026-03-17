package com.venkata.notification.controller;

import com.venkata.notification.kafka.NotificationProducer;
import com.venkata.notification.model.Notification;
import com.venkata.notification.model.NotificationEvent;
import com.venkata.notification.model.NotificationStatus;
import com.venkata.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationProducer producer;
    private final NotificationRepository repository;

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> send(@RequestBody NotificationEvent event) {
        event.setEventId(UUID.randomUUID().toString());
        event.setTimestamp(LocalDateTime.now());
        producer.publishEvent(event);
        return ResponseEntity.accepted().body(Map.of(
                "eventId", event.getEventId(),
                "status",  "QUEUED",
                "message", "Notification queued for delivery"
        ));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable String userId) {
        return ResponseEntity.ok(repository.findByUserId(userId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Notification>> getByStatus(@PathVariable NotificationStatus status) {
        return ResponseEntity.ok(repository.findByStatus(status));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("total",   repository.count());
        stats.put("sent",    repository.countByStatus(NotificationStatus.SENT));
        stats.put("pending", repository.countByStatus(NotificationStatus.PENDING));
        stats.put("failed",  repository.countByStatus(NotificationStatus.FAILED));
        return ResponseEntity.ok(stats);
    }
}
