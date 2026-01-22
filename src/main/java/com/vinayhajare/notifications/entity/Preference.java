package com.vinayhajare.notifications.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "preferences")
public class Preference {
    @Id
    private String userId;

    @Column(name = "channel_in_app")
    private boolean channelInApp = true;

    @Column(name = "channel_push")
    private boolean channelPush = false;

    @Column(name = "channel_email")
    private boolean channelEmail = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "digest_frequency")
	private DigestFrequency digestFrequency = DigestFrequency.IMMEDIATE;
	
	public enum DigestFrequency { IMMEDIATE, DAILY, WEEKLY }

	public Preference() {}

	public Preference(String userId) {
		this.userId = userId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public boolean isChannelInApp() {
		return channelInApp;
	}

	public void setChannelInApp(boolean channelInApp) {
		this.channelInApp = channelInApp;
	}

	public boolean isChannelPush() {
		return channelPush;
	}

	public void setChannelPush(boolean channelPush) {
		this.channelPush = channelPush;
	}

	public boolean isChannelEmail() {
		return channelEmail;
	}

	public void setChannelEmail(boolean channelEmail) {
		this.channelEmail = channelEmail;
	}

	public DigestFrequency getDigestFrequency() {
		return digestFrequency;
	}

	public void setDigestFrequency(DigestFrequency digestFrequency) {
		this.digestFrequency = digestFrequency;
	}
	
}
