package com.venkata.notification.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventId;

    private String eventType;
    private String recipientEmail;
    private String recipientPhone;
    private String userId;
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String channel;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    private String priority;
    private int retryCount;
    private String failureReason;

    private LocalDateTime createdAt;
    private LocalDateTime sentAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = NotificationStatus.PENDING;
        if (retryCount < 0) retryCount = 0;
    }
}
