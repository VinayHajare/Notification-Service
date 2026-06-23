package com.vinayhajare.notifications.processor;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.service.NotificationService;
import com.vinayhajare.notifications.service.PreferenceService;

@Component
public class EventProcessor {

    private static final Logger log = LoggerFactory.getLogger(EventProcessor.class);
    private static final String DEDUP_KEY_PREFIX = "notif:dedup:";

    private final NotificationService notificationService;
    private final PreferenceService preferenceService;
    private final RedisTemplate<String, String> redisTemplate;

    public EventProcessor(NotificationService notificationService,
                          PreferenceService preferenceService,
                          RedisTemplate<String, String> redisTemplate) {
        this.notificationService = notificationService;
        this.preferenceService = preferenceService;
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(topics = "notifications-topic", groupId = "notification-group")
    public void processImmediateEvent(EventDto event) {
        processEvent(event, true);
    }

    @KafkaListener(topics = "batch-notifications-topic", groupId = "notification-group")
    public void processBatchEvent(EventDto event) {
        processEvent(event, false);
    }

    private void processEvent(EventDto event, boolean isImmediate) {
        String dedupKey = DEDUP_KEY_PREFIX + event.getIdempotencyKey();

        Boolean isNew = redisTemplate.opsForValue()
                .setIfAbsent(dedupKey, "processed", Duration.ofHours(24));

        if (Boolean.FALSE.equals(isNew)) {
            log.warn("Duplicate event skipped: {}", dedupKey);
            return;
        }

        try {
            Preference pref = preferenceService.getPreference(event.getReceiver());
            notificationService.createAsync(event, pref);
            log.info("Successfully processed {} event for user: {}", 
                    isImmediate ? "immediate" : "batch", event.getReceiver());
        } catch (Exception e) {
            log.error("Failed to process event for user {}: {}", event.getReceiver(), e.getMessage(), e);
            // TODO: Send to DLQ topic in production
        }
    }
}