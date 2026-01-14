package com.vinayhajare.notifications.dto;

import jakarta.validation.constraints.NotBlank;

public class EventDto {
	@NotBlank
	private String eventType;
	private String actor;
	@NotBlank
	private String receiver;
	private String object;
	
	public EventDto() {}

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public String getActor() {
		return actor;
	}

	public void setActor(String actor) {
		this.actor = actor;
	}

	public String getReceiver() {
		return receiver;
	}

	public void setReceiver(String receiver) {
		this.receiver = receiver;
	}

	public String getObject() {
		return object;
	}

	public void setObject(String object) {
		this.object = object;
	}
}
