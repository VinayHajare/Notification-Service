package com.vinayhajare.notifications.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vinayhajare.notifications.dto.EventDto;
import com.vinayhajare.notifications.entity.Notification;
import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.service.NotificationService;
import com.vinayhajare.notifications.service.PreferenceService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;



@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
	
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private PreferenceService preferenceService;

    @PostMapping("/notify")
    public ResponseEntity<Void> createNotification(@Valid @RequestBody EventDto event) {
    	notificationService.enqueue(event);
    	return ResponseEntity.accepted().build(); // 202 Accepted
    }

    @GetMapping("/{receiverId}")
    public ResponseEntity<List<Notification>> getNotifications(@PathVariable String receiverId) {
        return ResponseEntity.ok(notificationService.findByReceiver(receiverId));
    }
    
    @PutMapping("/preferences/{userId}")
    public ResponseEntity<Preference> updatePreference(@PathVariable String userId, @RequestBody Preference pref) {
        pref.setUserId(userId);
        return ResponseEntity.ok(preferenceService.savePreference(pref));
    }

    @GetMapping("/preferences/{userId}")
    public ResponseEntity<Preference> getPreference(@PathVariable String userId) {
        return ResponseEntity.ok(preferenceService.getPreference(userId));
    }
}