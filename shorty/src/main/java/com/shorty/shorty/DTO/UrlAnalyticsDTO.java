package com.shorty.shorty.DTO;

/**
 * DTO for returning analytics data for a shortened URL.
 * This class defines the structure of the JSON response.
 */
public class UrlAnalyticsDTO {

	private String shortUrl;
	private String longUrl;
	private long totalClicks;

	public UrlAnalyticsDTO() {
	}

	public UrlAnalyticsDTO(String shortUrl, String longUrl, long totalClicks) {
		this.shortUrl = shortUrl;
		this.longUrl = longUrl;
		this.totalClicks = totalClicks;
	}

	// --- Standard Getters and Setters ---

	public String getShortUrl() {
		return shortUrl;
	}

	public void setShortUrl(String shortUrl) {
		this.shortUrl = shortUrl;
	}

	public String getLongUrl() {
		return longUrl;
	}

	public void setLongUrl(String longUrl) {
		this.longUrl = longUrl;
	}

	public long getTotalClicks() {
		return totalClicks;
	}

	public void setTotalClicks(long totalClicks) {
		this.totalClicks = totalClicks;
	}
}
