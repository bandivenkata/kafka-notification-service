package com.venkata.notification.service;

import com.venkata.notification.model.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {

    public void send(NotificationEvent event) {
        // In production: integrate with Twilio or AWS SNS
        log.info("SMS SENT → to={} message={}",
                event.getRecipientPhone(),
                event.getMessage().substring(0, Math.min(160, event.getMessage().length())));
    }
}
