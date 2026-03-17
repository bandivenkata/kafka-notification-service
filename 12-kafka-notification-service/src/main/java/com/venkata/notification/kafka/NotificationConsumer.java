package com.venkata.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.venkata.notification.model.NotificationEvent;
import com.venkata.notification.service.NotificationDispatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationDispatchService dispatchService;

    @RetryableTopic(
        attempts = "3",
        backoff = @Backoff(delay = 2000, multiplier = 2.0),
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
        dltTopicSuffix = "-dead-letter"
    )
    @KafkaListener(
        topics = {
            NotificationProducer.TOPIC_EMAIL,
            NotificationProducer.TOPIC_SMS,
            NotificationProducer.TOPIC_PUSH
        },
        groupId = "notification-service-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record) {
        log.info("Received event from topic={} partition={} offset={}",
                record.topic(), record.partition(), record.offset());
        try {
            NotificationEvent event = objectMapper.readValue(record.value(), NotificationEvent.class);
            dispatchService.dispatch(event);
        } catch (Exception e) {
            log.error("Failed to process event key={}: {}", record.key(), e.getMessage());
            throw new RuntimeException("Processing failed", e); // triggers retry
        }
    }

    @KafkaListener(
        topics = NotificationProducer.TOPIC_DEAD_LETTER,
        groupId = "notification-dlq-group"
    )
    public void consumeDeadLetter(ConsumerRecord<String, String> record) {
        log.error("Dead-letter received: topic={} key={} value={}",
                record.topic(), record.key(), record.value());
        // Could save to DB, alert ops team, etc.
    }
}
