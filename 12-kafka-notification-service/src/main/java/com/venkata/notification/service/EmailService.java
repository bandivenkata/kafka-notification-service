package com.venkata.notification.service;

import com.venkata.notification.model.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void send(NotificationEvent event) {
        // In production: integrate with SendGrid, AWS SES, or JavaMailSender
        log.info("EMAIL SENT → to={} subject={} body={}",
                event.getRecipientEmail(),
                event.getSubject(),
                event.getMessage().substring(0, Math.min(50, event.getMessage().length())));
    }
}
