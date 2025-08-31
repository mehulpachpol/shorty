package com.shorty.shorty.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// --- DTO for the response containing the shortened URL ---

public class ShortUrlResponseDTO {
	private String shortUrl;

	public ShortUrlResponseDTO(String shortUrl) {
		this.shortUrl = shortUrl;
	}
	public String getShortUrl() {
		return shortUrl;
	}
	public void setShortUrl(String shortUrl) {
		this.shortUrl = shortUrl;
	}
}