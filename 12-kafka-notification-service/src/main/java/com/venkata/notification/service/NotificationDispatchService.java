package com.venkata.notification.service;

import com.venkata.notification.model.Notification;
import com.venkata.notification.model.NotificationEvent;
import com.venkata.notification.model.NotificationStatus;
import com.venkata.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationDispatchService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    @Async
    public void dispatch(NotificationEvent event) {
        Notification notification = saveNotification(event, NotificationStatus.PENDING);

        try {
            switch (event.getChannel() != null ? event.getChannel().toUpperCase() : "EMAIL") {
                case "EMAIL" -> emailService.send(event);
                case "SMS"   -> smsService.send(event);
                case "PUSH"  -> log.info("PUSH notification sent to userId={}", event.getUserId());
                default      -> log.warn("Unknown channel: {}", event.getChannel());
            }

            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            log.info("Notification dispatched: eventId={} channel={} type={}",
                    event.getEventId(), event.getChannel(), event.getEventType());

        } catch (Exception e) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setFailureReason(e.getMessage());
            notification.setRetryCount(notification.getRetryCount() + 1);
            log.error("Dispatch failed for eventId={}: {}", event.getEventId(), e.getMessage());
            throw new RuntimeException("Dispatch failed", e);
        } finally {
            notificationRepository.save(notification);
        }
    }

    private Notification saveNotification(NotificationEvent event, NotificationStatus status) {
        return notificationRepository.save(Notification.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .recipientEmail(event.getRecipientEmail())
                .recipientPhone(event.getRecipientPhone())
                .userId(event.getUserId())
                .subject(event.getSubject())
                .message(event.getMessage())
                .channel(event.getChannel())
                .priority(event.getPriority())
                .status(status)
                .retryCount(0)
                .build());
    }
}
