package com.vinayhajare.notifications.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.entity.Notification;
import com.vinayhajare.notifications.repository.NotificationRepository;

@Service
public class NotificationService {
	@Autowired
	private NotificationRepository repository;
	
	public Notification create(EventDto event) {
        String message = String.format("%s %s your %s '%s'", 
            event.getActor(), "liked", event.getEventType(), event.getObject());
        Notification notif = new Notification(event.getReceiver(), event.getActor(), 
            event.getEventType(), event.getObject(), message);
        return repository.save(notif);
    }

    public List<Notification> findByReceiver(String receiverId) {
        return repository.findByReceiverIdOrderByCreatedAtDesc(receiverId);
    }
}
