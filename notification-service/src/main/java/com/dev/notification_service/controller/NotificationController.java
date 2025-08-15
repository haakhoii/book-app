package com.dev.notification_service.controller;

import com.dev.event.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationController {
    @KafkaListener(topics = "notification-delivery")
    public void listen(NotificationEvent message) {
        log.info("📨 Received notification event:");
        log.info("➡️ Channel: {}", message.getChannel());
        log.info("➡️ Recipient: {}", message.getRecipient());
        log.info("➡️ Subject: {}", message.getSubject());
        log.info("➡️ Body: {}", message.getBody());
        log.info("📢 Notification: {}", message.getBody());

        log.info("===========================================");
    }
}
