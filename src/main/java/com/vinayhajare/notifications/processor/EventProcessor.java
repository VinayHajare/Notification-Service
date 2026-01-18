package com.vinayhajare.notifications.processor;

import java.util.concurrent.BlockingQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.service.NotificationService;

@Component
public class EventProcessor {
    private static final Logger log = LoggerFactory.getLogger(EventProcessor.class);

    @Autowired
    @Qualifier("eventQueue")
    private BlockingQueue<EventDto> eventQueue;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final String DEDUP_KEY_PREFIX = "notif:dedup:";

    @Scheduled(fixedRate = 1000)  // Poll every second; optimize later
    public void processEvents() {
        while (!eventQueue.isEmpty()) {
            try {
                EventDto event = eventQueue.poll();
                String dedupKey = DEDUP_KEY_PREFIX + event.getIdempotencyKey();
               
                // Dedup check: Set NX (only if not exists), expire in 24h
                Boolean isNew = redisTemplate.opsForValue().setIfAbsent(dedupKey, "processed", java.time.Duration.ofHours(24));
                if (Boolean.TRUE.equals(isNew)) {
                    notificationService.createAsync(event);  // Now async/retryable
                    log.info("Processed event: {}", event.getEventType());
                } else {
                    log.warn("Duplicate event skipped: {}", dedupKey);
                }
            } catch (Exception e) {
                log.error("Error processing event", e);
                // Re-queue or dead-letter in future
            }
        }
    }
}