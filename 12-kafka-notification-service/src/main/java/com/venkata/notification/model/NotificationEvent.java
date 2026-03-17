package com.venkata.notification.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {
    private String eventId;
    private String eventType;       // ORDER_PLACED, PAYMENT_SUCCESS, SHIPMENT_UPDATE, etc.
    private String recipientEmail;
    private String recipientPhone;
    private String userId;
    private String subject;
    private String message;
    private String channel;         // EMAIL, SMS, PUSH
    private LocalDateTime timestamp;
    private String correlationId;
    private String priority;        // HIGH, MEDIUM, LOW
}
