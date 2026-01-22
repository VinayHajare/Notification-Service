package com.vinayhajare.notifications.processor;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private PreferenceService preferenceService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final String DEDUP_KEY_PREFIX = "notif:dedup:";

    @KafkaListener(topics = "notifications-topic", groupId = "notification-group")
    public void processEvent(EventDto event) {
        String dedupKey = DEDUP_KEY_PREFIX + event.getIdempotencyKey();
        Boolean isNew = redisTemplate.opsForValue().setIfAbsent(dedupKey, "processed", Duration.ofHours(24));
        if (Boolean.TRUE.equals(isNew)) {
            Preference pref = preferenceService.getPreference(event.getReceiver());
            notificationService.createAsync(event, pref);
            log.info("Processed event: {}", event.getEventType());
        } else {
            log.warn("Duplicate skipped: {}", dedupKey);
        }
    }
}