package com.vinayhajare.notifications.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "batch_events")
public class BatchEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@Column(nullable = false)
	private String receiverId;
	
	@Column(nullable = false, length = 50)
	private String eventType;
	
	@Column
	private String actorId;
	
	@Column
	private String objectId;
	
	@Column(columnDefinition = "TEXT")
	private String message;
	
	@Column(nullable = false)
	private LocalDateTime digestWindow;
	
	@Column
	private boolean processed = false;

	public BatchEvent() { }
	
	public BatchEvent(@NotBlank String receiverId, @NotBlank String eventType, String actorId, String objectId, String message,
			LocalDateTime digestWindow) {
		this.receiverId = receiverId;
		this.eventType = eventType;
		this.actorId= actorId;
		this.objectId = objectId;
		this.message = message;
		this.digestWindow = digestWindow;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getReceiverId() {
		return receiverId;
	}

	public void setReceiverId(String receiverId) {
		this.receiverId = receiverId;
	}

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public String getActorId() {
		return actorId;
	}

	public void setActorId(String actorId) {
		this.actorId = actorId;
	}

	public String getObjectId() {
		return objectId;
	}

	public void setObjectId(String objectId) {
		this.objectId = objectId;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public LocalDateTime getDigestWindow() {
		return digestWindow;
	}

	public void setDigestWindow(LocalDateTime digestWindow) {
		this.digestWindow = digestWindow;
	}

	public boolean isProcessed() {
		return processed;
	}

	public void setProcessed(boolean processed) {
		this.processed = processed;
	}
	
}
