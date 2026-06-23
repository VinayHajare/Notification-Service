package com.vinayhajare.notifications.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.entity.BatchEvent;
import com.vinayhajare.notifications.entity.Notification;
import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.repository.BatchEventRepository;
import com.vinayhajare.notifications.repository.NotificationRepository;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Autowired private NotificationRepository notificationRepository;
    @Autowired private BatchEventRepository batchEventRepository;
    @Autowired private KafkaTemplate<String, EventDto> kafkaTemplate;
    @Autowired private PreferenceService preferenceService;
    @Autowired private PushService pushService;
    @Autowired private EmailService emailService;

    public void enqueue(EventDto event) {
        Preference pref = preferenceService.getPreference(event.getReceiver());
        String topic = (pref.getDigestFrequency() == Preference.DigestFrequency.IMMEDIATE) 
                ? "notifications-topic" 
                : "batch-notifications-topic";
        
        kafkaTemplate.send(topic, event.getReceiver(), event);
        log.debug("Event enqueued to topic: {} for user: {}", topic, event.getReceiver());
    }

    @Async
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2.0))
    @Transactional
    public void createAsync(EventDto event, Preference pref) {
        String message = buildMessage(event);

        if (pref.getDigestFrequency() == Preference.DigestFrequency.IMMEDIATE) {
            processImmediate(event, pref, message);
        } else {
            stageForBatch(event, message);
        }
    }

    private String buildMessage(EventDto event) {
        return String.format("%s %s your %s '%s'", 
                event.getActor(), event.getEventType(), event.getEventType(), event.getObject());
    }

    private void processImmediate(EventDto event, Preference pref, String message) {
        Notification notif = new Notification(
                event.getReceiver(), event.getActor(), 
                event.getEventType(), event.getObject(), message);

        if (pref.isChannelInApp()) {
            notificationRepository.save(notif);
        }
        if (pref.isChannelPush()) {
            pushService.sendPush(event.getReceiver(), message);
        }
        if (pref.isChannelEmail()) {
            emailService.sendEmail(event.getReceiver() + "@example.com", "New Notification", message);
        }

        log.info("Immediate notification delivered to: {}", event.getReceiver());
    }

    private void stageForBatch(EventDto event, String message) {
        BatchEvent batchEvent = new BatchEvent();
        batchEvent.setReceiverId(event.getReceiver());
        batchEvent.setActorId(event.getActor());
        batchEvent.setEventType(event.getEventType());
        batchEvent.setObjectId(event.getObject());
        batchEvent.setMessage(message);
        batchEvent.setDigestWindow(calculateDigestWindow());

        batchEventRepository.save(batchEvent);
        log.debug("Event staged for batch processing for user: {}", event.getReceiver());
    }

    private LocalDateTime calculateDigestWindow() {
        LocalDateTime now = LocalDateTime.now();
        // Daily for simplicity - extend for weekly
        return now.truncatedTo(ChronoUnit.DAYS);
    }

    // For Controller
    public java.util.List<Notification> getNotificationsByReceiver(String receiverId) {
        return notificationRepository.findByReceiverIdOrderByCreatedAtDesc(receiverId);
    }
}
