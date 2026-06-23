package com.vinayhajare.notifications.service;

import java.io.FileInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;

import jakarta.annotation.PostConstruct;

@Service
public class PushService {

    private static final Logger log = LoggerFactory.getLogger(PushService.class);

    @Value("${firebase.credentials-path}")
    private String credentialsPath;

    private FirebaseMessaging firebaseMessaging;

    @PostConstruct
    public void init() {
        try {
            FileInputStream serviceAccount = new FileInputStream(credentialsPath);
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            firebaseMessaging = FirebaseMessaging.getInstance();
            log.info("Firebase initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize Firebase", e);
        }
    }

    public void sendPush(String userIdOrToken, String body) {
        try {
            Message message = Message.builder()
                    .setToken(userIdOrToken) // In prod, map userId to device token
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle("Notification")
                            .setBody(body)
                            .build())
                    .build();
            String response = firebaseMessaging.send(message);
            log.info("FCM push sent successfully: {}", response);
        } catch (Exception e) {
            log.error("FCM push failed for user {}", userIdOrToken, e);
            // TODO: Retry or DLQ
        }
    }
}