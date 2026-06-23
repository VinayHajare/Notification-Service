package com.vinayhajare.notifications.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vinayhajare.notifications.entity.BatchEvent;

@Repository
public interface BatchEventRepository extends JpaRepository<BatchEvent, Long> {
    List<BatchEvent> findByReceiverIdAndDigestWindowAndProcessedFalse(String receiverId, LocalDateTime window);
}
