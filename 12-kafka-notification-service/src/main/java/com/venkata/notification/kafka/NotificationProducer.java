package com.venkata.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.venkata.notification.model.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public static final String TOPIC_NOTIFICATIONS   = "notification-events";
    public static final String TOPIC_EMAIL           = "email-notifications";
    public static final String TOPIC_SMS             = "sms-notifications";
    public static final String TOPIC_PUSH            = "push-notifications";
    public static final String TOPIC_DEAD_LETTER     = "notification-dead-letter";

    public void publishEvent(NotificationEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            String topic   = resolveTopicByChannel(event.getChannel());

            CompletableFuture<SendResult<String, String>> future =
                    kafkaTemplate.send(topic, event.getEventId(), payload);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Published [{}] to topic={} partition={} offset={}",
                            event.getEventType(), topic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to publish event={} error={}", event.getEventId(), ex.getMessage());
                    publishToDeadLetter(event, ex.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error serializing event: {}", e.getMessage());
        }
    }

    private void publishToDeadLetter(NotificationEvent event, String reason) {
        try {
            event.setMessage("DEAD_LETTER: " + reason + " | Original: " + event.getMessage());
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC_DEAD_LETTER, event.getEventId(), payload);
            log.warn("Event {} sent to dead-letter queue", event.getEventId());
        } catch (Exception ex) {
            log.error("Failed to send to dead letter: {}", ex.getMessage());
        }
    }

    private String resolveTopicByChannel(String channel) {
        return switch (channel != null ? channel.toUpperCase() : "EMAIL") {
            case "SMS"   -> TOPIC_SMS;
            case "PUSH"  -> TOPIC_PUSH;
            default      -> TOPIC_EMAIL;
        };
    }
}
