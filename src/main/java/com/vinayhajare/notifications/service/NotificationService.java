package com.vinayhajare.notifications.service;

import java.util.List;
import java.util.concurrent.BlockingQueue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.entity.Notification;
import com.vinayhajare.notifications.repository.NotificationRepository;

@Service
public class NotificationService {
	@Autowired
	private NotificationRepository repository;
	
	@Autowired
    @Qualifier("eventQueue")
    private BlockingQueue<EventDto> eventQueue;

    public void enqueue(EventDto event) {
        eventQueue.offer(event);  // Add to queue; if full, handle backpressure later
    }

    @Async
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void createAsync(EventDto event) {
        String message = String.format("%s %sed your %s '%s'",
                event.getActor(), event.getEventType(), "post", event.getObject());
        Notification notif = new Notification(event.getReceiver(), event.getActor(),
                event.getEventType(), event.getObject(), message);
        repository.save(notif);
    }

    public List<Notification> findByReceiver(String receiverId) {
        return repository.findByReceiverIdOrderByCreatedAtDesc(receiverId);
    }
}
