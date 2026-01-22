package com.vinayhajare.notifications.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.entity.Notification;
import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.repository.NotificationRepository;

@Service
public class NotificationService {
	private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
	
	@Autowired
	private NotificationRepository repository;
	
	@Autowired
	private JavaMailSender javaMailSender;
	
	@Autowired
    private KafkaTemplate<String, EventDto> kafkaTemplate;

    public void enqueue(EventDto event) {
        kafkaTemplate.send("notifications-topic", event.getReceiver(), event);
    }

    @Async
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void createAsync(EventDto event, Preference pref) {
    	// Message Generation
        String message = String.format("%s %sed your %s '%s'", 
        		event.getActor(), event.getEventType(), "post", event.getObject());
        
        Notification notif = new Notification(event.getReceiver(), event.getActor(),
                event.getEventType(), event.getObject(), message);
        
        if (pref.isChannelInApp()) {
            repository.save(notif);
        }
        if (pref.isChannelPush()) {
            // Stub: log
            log.info("Push stub: Sending to {} - {}", event.getReceiver(), message);
        }
        if (pref.isChannelEmail()) {
            // Stub: Use SimpleMailMessage
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(event.getReceiver() + "@example.com");  // Stub email
            mail.setSubject("Notification");
            mail.setText(message);
            javaMailSender.send(mail);
        }
    }

    public List<Notification> findByReceiver(String receiverId) {
        return repository.findByReceiverIdOrderByCreatedAtDesc(receiverId);
    }
}
