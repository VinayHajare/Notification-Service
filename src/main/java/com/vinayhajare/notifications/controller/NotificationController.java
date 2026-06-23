package com.vinayhajare.notifications.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    private final NotificationService notificationService;
    private final PreferenceService preferenceService;

    public NotificationController(NotificationService notificationService,
                                  PreferenceService preferenceService) {
        this.notificationService = notificationService;
        this.preferenceService = preferenceService;
    }

    @PreAuthorize("hasRole('SERVICE')")
    @PostMapping("/notify")
    public ResponseEntity<Void> notify(@Valid @RequestBody EventDto event) {
        notificationService.enqueue(event);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{receiverId}")
    public ResponseEntity<List<Notification>> getNotifications(@PathVariable String receiverId) {
        // Add pagination in future
        return ResponseEntity.ok(notificationService.getNotificationsByReceiver(receiverId));
    }

    @PreAuthorize("hasAnyRole('USER', 'SERVICE')")
    @GetMapping("/preferences/{userId}")
    public ResponseEntity<Preference> getPreference(@PathVariable String userId) {
        return ResponseEntity.ok(preferenceService.getPreference(userId));
    }

    @PreAuthorize("hasAnyRole('USER', 'SERVICE')")
    @PutMapping("/preferences/{userId}")
    public ResponseEntity<Preference> updatePreference(@PathVariable String userId,
                                                       @RequestBody Preference preference) {
        preference.setUserId(userId);
        return ResponseEntity.ok(preferenceService.savePreference(preference));
    }
}