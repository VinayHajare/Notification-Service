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
import com.vinayhajare.notifications.service.NotificationService;

import jakarta.validation.Valid;



@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @PostMapping("/notify")
    public ResponseEntity<Notification> createNotification(@Valid @RequestBody EventDto event) {
        try {
            Notification notif = notificationService.create(event);
            return ResponseEntity.status(201).body(notif);
        } catch (Exception e) {
            // Basic retry or log; enhance later
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{receiverId}")
    public ResponseEntity<List<Notification>> getNotifications(@PathVariable String receiverId) {
        return ResponseEntity.ok(notificationService.findByReceiver(receiverId));
    }
}