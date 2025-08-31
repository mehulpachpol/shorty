package com.shorty.shorty.service;

import com.shorty.shorty.DTO.UrlAnalyticsDTO;
import com.shorty.shorty.event.UrlClickedEvent;
import com.shorty.shorty.exception.ResourceNotFoundException;
import com.shorty.shorty.models.UrlMapping;
import com.shorty.shorty.repository.ClickEventRepository;
import com.shorty.shorty.repository.UrlMappingRepository;
import com.shorty.shorty.utils.Base62Encoder;
import com.shorty.shorty.utils.SnowflakeIdGenerator;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
public class UrlShortenerService {

	private static final Logger logger = LoggerFactory.getLogger(UrlShortenerService.class);

	private final UrlMappingRepository urlMappingRepository;
	private final RedisTemplate<String, String> redisTemplate;
	private final SnowflakeIdGenerator snowflakeIdGenerator;
	private final String baseUrl;
	// NEW: Spring's event publisher. This replaces the ClickEventRepository.
	private final ApplicationEventPublisher eventPublisher;
	@Autowired
	private ClickEventRepository clickEventRepository;

	public UrlShortenerService(UrlMappingRepository urlMappingRepository,
							   RedisTemplate<String, String> redisTemplate,
							   SnowflakeIdGenerator snowflakeIdGenerator,
							   @Value("${app.baseUrl}") String baseUrl,
							   ApplicationEventPublisher eventPublisher) { // <-- INJECT the publisher
		this.urlMappingRepository = urlMappingRepository;
		this.redisTemplate = redisTemplate;
		this.snowflakeIdGenerator = snowflakeIdGenerator;
		this.baseUrl = baseUrl;
		this.eventPublisher = eventPublisher; // <-- ASSIGN the publisher
	}

	/**
	 * Creates a short URL. This logic remains unchanged.
	 */
	@Transactional
	public String shortenUrl(String longUrl) {
		long uniqueId = snowflakeIdGenerator.nextId();
		String shortKey = Base62Encoder.encode(uniqueId);

		UrlMapping urlMapping = new UrlMapping();
		urlMapping.setLongUrl(longUrl);
		urlMapping.setShortKey(shortKey);

		urlMappingRepository.save(urlMapping);
		logger.info("Saved new URL mapping with short key: {}", shortKey);

		return baseUrl + shortKey;
	}

	/**
	 * Retrieves the original long URL and publishes a click event asynchronously.
	 * This method no longer writes to the database, so the @Transactional annotation has been removed.
	 */
	public String getLongUrl(String shortKey, HttpServletRequest request) {

		String ipAddress;
		// Check for the X-Forwarded-For header first.
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isEmpty()) {
			// This header can contain a comma-separated list of IPs. The first one is the original client.
			ipAddress = forwardedFor.split(",")[0].trim();
		} else {
			// Fall back to the direct remote address if the header is not present.
			ipAddress = request.getRemoteAddr();
		}
		// Extract the required details from the HTTP request.
		String userAgent = request.getHeader("User-Agent");

		String cachedLongUrl = redisTemplate.opsForValue().get(shortKey);
		if (cachedLongUrl != null) {
			logger.info("Cache hit for short key: {}. Returning cached URL immediately.", shortKey);
			// Publish the detailed event. This happens in the background.
			eventPublisher.publishEvent(new UrlClickedEvent(this, shortKey, ipAddress, userAgent));
			return cachedLongUrl;
		}

		logger.info("Cache miss for short key: {}. Fetching from database.", shortKey);
		UrlMapping urlMapping = urlMappingRepository.findByShortKey(shortKey)
				.orElseThrow(() -> new ResourceNotFoundException("URL not found for short key: " + shortKey));

		// Publish the detailed event here as well.
		eventPublisher.publishEvent(new UrlClickedEvent(this, shortKey, ipAddress, userAgent));

		// Store in cache for next time
		redisTemplate.opsForValue().set(shortKey, urlMapping.getLongUrl(), 24, TimeUnit.HOURS);

		return urlMapping.getLongUrl();
	}

	public UrlAnalyticsDTO getAnalytics(String shortKey) {
		// 1. Find the UrlMapping entity from the database.
		UrlMapping urlMapping = urlMappingRepository.findByShortKey(shortKey)
				.orElseThrow(() -> new ResourceNotFoundException("URL not found for short key: " + shortKey));

		// 2. Use the new repository method to efficiently count the clicks.
		long totalClicks = clickEventRepository.countByUrlMapping(urlMapping);

		// 3. Assemble the DTO and return it.
		String shortUrl = baseUrl + shortKey;
		return new UrlAnalyticsDTO(shortUrl, urlMapping.getLongUrl(), totalClicks);
	}
}

