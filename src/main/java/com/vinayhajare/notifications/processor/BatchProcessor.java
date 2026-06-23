package com.vinayhajare.notifications.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vinayhajare.notifications.entity.BatchEvent;
import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.repository.BatchEventRepository;
import com.vinayhajare.notifications.service.EmailService;
import com.vinayhajare.notifications.service.PreferenceService;
import com.vinayhajare.notifications.service.PushService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class BatchProcessor {

    private static final Logger log = LoggerFactory.getLogger(BatchProcessor.class);

    @Autowired private BatchEventRepository batchEventRepository;
    @Autowired private PreferenceService preferenceService;
    @Autowired private PushService pushService;
    @Autowired private EmailService emailService;

    @Scheduled(cron = "0 0 * * * ?") // Run every hour - adjust as needed
    @Transactional
    public void processDailyBatches() {
        LocalDateTime window = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.DAYS);

        List<BatchEvent> unprocessed = batchEventRepository
                .findByReceiverIdAndDigestWindowAndProcessedFalse(null, window); // null = all users

        if (unprocessed.isEmpty()) return;

        // Group by receiver
        Map<String, List<BatchEvent>> grouped = unprocessed.stream()
                .collect(Collectors.groupingBy(BatchEvent::getReceiverId));

        grouped.forEach((receiverId, events) -> {
            try {
                Preference pref = preferenceService.getPreference(receiverId);

                String summary = buildBatchSummary(events);

                if (pref.isChannelInApp()) {
                    // Still save individual notifications for UI
                    events.forEach(e -> {
                        // Convert to Notification if needed
                    });
                }
                if (pref.isChannelPush()) {
                    pushService.sendPush(receiverId, summary);
                }
                if (pref.isChannelEmail()) {
                    emailService.sendEmail(receiverId + "@example.com", 
                            "Your Daily Digest", summary);
                }

                // Mark as processed
                events.forEach(e -> e.setProcessed(true));
                batchEventRepository.saveAll(events);

                log.info("Batch processed for user {} with {} events", receiverId, events.size());
            } catch (Exception e) {
                log.error("Failed to process batch for user {}", receiverId, e);
            }
        });
    }

    private String buildBatchSummary(List<BatchEvent> events) {
        StringBuilder sb = new StringBuilder("You have ").append(events.size()).append(" new notifications:\n\n");
        events.forEach(e -> sb.append("• ").append(e.getMessage()).append("\n"));
        return sb.toString();
    }
}
