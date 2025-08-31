package com.shorty.shorty.event;

import org.springframework.context.ApplicationEvent;

public class UrlClickedEvent extends ApplicationEvent {

	private final String shortKey;
	private final String ipAddress;
	private final String userAgent;

	/**
	 * Updated constructor to hold all necessary click details.
	 */
	public UrlClickedEvent(Object source, String shortKey, String ipAddress, String userAgent) {
		super(source);
		this.shortKey = shortKey;
		this.ipAddress = ipAddress;
		this.userAgent = userAgent;
	}

	// Getters for the new fields
	public String getShortKey() {
		return shortKey;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public String getUserAgent() {
		return userAgent;
	}
}