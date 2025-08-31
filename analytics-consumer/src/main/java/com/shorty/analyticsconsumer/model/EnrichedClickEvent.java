package com.shorty.analyticsconsumer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.Mapping; // <-- NEW IMPORT

import java.time.Instant;

@Document(indexName = "click_events")
// --- THIS IS THE CRUCIAL ADDITION ---
// This annotation tells Spring Data exactly how to create the index mapping.
// It creates a ".keyword" sub-field for our text fields, which is what we need for aggregations in Grafana.
@Mapping(mappingPath = "elasticsearch/click_events_mapping.json")
public class EnrichedClickEvent {

	@Id
	private String id;

	@Field(type = FieldType.Keyword)
	private String shortKey;

	@Field(type = FieldType.Ip)
	private String ipAddress;

	@Field(type = FieldType.Date)
	private Instant timestamp;

	@Field(type = FieldType.Text, fielddata = true) // fielddata=true can help with some text-based aggregations
	private String userAgent;

	@Field(type = FieldType.Text, fielddata = true)
	private String country;

	@Field(type = FieldType.Text, fielddata = true)
	private String city;

	@Field(type = FieldType.Text, fielddata = true)
	private String os;

	@Field(type = FieldType.Text, fielddata = true)
	private String browser;

	// Getters and Setters remain the same...
	public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public String getShortKey() { return shortKey; }
	public void setShortKey(String shortKey) { this.shortKey = shortKey; }
	public String getIpAddress() { return ipAddress; }
	public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
	public Instant getTimestamp() { return timestamp; }
	public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
	public String getUserAgent() { return userAgent; }
	public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
	public String getCountry() { return country; }
	public void setCountry(String country) { this.country = country; }
	public String getCity() { return city; }
	public void setCity(String city) { this.city = city; }
	public String getOs() { return os; }
	public void setOs(String os) { this.os = os; }
	public String getBrowser() { return browser; }
	public void setBrowser(String browser) { this.browser = browser; }
}
