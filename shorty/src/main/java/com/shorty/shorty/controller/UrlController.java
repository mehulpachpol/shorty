package com.shorty.shorty.controller;
import com.shorty.shorty.DTO.ShortUrlRequestDTO;
import com.shorty.shorty.DTO.ShortUrlResponseDTO;
import com.shorty.shorty.DTO.UrlAnalyticsDTO;
import com.shorty.shorty.exception.GlobalExceptionHandler;
import com.shorty.shorty.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
public class UrlController {

	private final UrlShortenerService urlShortenerService;
	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Dependency injection via constructor
	public UrlController(UrlShortenerService urlShortenerService) {
		this.urlShortenerService = urlShortenerService;
	}

	/**
	 * API endpoint to create a new short URL.
	 * POST /api/v1/shorten
	 *
	 * @param requestDto DTO containing the long URL to be shortened.
	 * @return A response entity with the new short URL.
	 */
	@PostMapping("/api/v1/shorten")
	public ResponseEntity<ShortUrlResponseDTO> shortenUrl(@RequestBody ShortUrlRequestDTO requestDto) {
		logger.info("Received request to shorten URL: {}", requestDto.getLongUrl());
		String shortUrl = urlShortenerService.shortenUrl(requestDto.getLongUrl());
		ShortUrlResponseDTO responseDto = new ShortUrlResponseDTO(shortUrl);
		logger.info("Short URL created: {}", shortUrl);
		return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
	}

	/**
	 * Redirects a short URL to its original long URL.
	 * GET /{shortKey}
	 *
	 * @param shortKey The unique key identifying the long URL.
	 * @param response The HttpServletResponse to handle the redirect.
	 * @throws IOException If an input or output exception occurs.
	 */
	@GetMapping("/{shortKey}")
	public void redirectToLongUrl(@PathVariable String shortKey,
								  HttpServletRequest request, // <-- ADD THIS PARAMETER
								  HttpServletResponse response) throws IOException {
		// We now pass the entire request object to the service layer
		String longUrl = urlShortenerService.getLongUrl(shortKey, request);
		response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
		response.setHeader("Location", longUrl);
		response.setHeader("Connection", "close");
	}

	@GetMapping("/api/v1/analytics/{shortKey}")
	public ResponseEntity<UrlAnalyticsDTO> getUrlAnalytics(@PathVariable String shortKey) {
		UrlAnalyticsDTO analyticsDto = urlShortenerService.getAnalytics(shortKey);
		return ResponseEntity.ok(analyticsDto);
	}
}

