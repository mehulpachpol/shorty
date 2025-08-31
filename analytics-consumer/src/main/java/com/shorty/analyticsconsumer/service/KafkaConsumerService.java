package com.shorty.analyticsconsumer.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shorty.analyticsconsumer.model.EnrichedClickEvent;
import com.shorty.analyticsconsumer.model.GeoIpInfo;
import com.shorty.analyticsconsumer.model.UserAgentInfo;
import com.shorty.analyticsconsumer.repository.EnrichedClickEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class KafkaConsumerService {

	private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

	private final GeoIpService geoIpService;
	private final UserAgentParsingService userAgentParsingService;
	private final EnrichedClickEventRepository enrichedClickEventRepository;
	private final ObjectMapper objectMapper;

	public KafkaConsumerService(GeoIpService geoIpService,
								UserAgentParsingService userAgentParsingService,
								EnrichedClickEventRepository enrichedClickEventRepository) {
		this.geoIpService = geoIpService;
		this.userAgentParsingService = userAgentParsingService;
		this.enrichedClickEventRepository = enrichedClickEventRepository;
		this.objectMapper = new ObjectMapper();
	}

	@KafkaListener(topics = "url_clicks", groupId = "analytics_group")
	public void consumeClickEvent(String message) {
		logger.info("Received message from Kafka: {}", message);
		try {
			// 1. Deserialize the raw JSON message from Kafka
			Map<String, Object> rawEvent = objectMapper.readValue(message, new TypeReference<>() {});

			String ipAddress = (String) rawEvent.get("ipAddress");
			String userAgent = (String) rawEvent.get("userAgent");

			// 2. Call our enrichment services
			GeoIpInfo geoIpInfo = geoIpService.enrichLocation(ipAddress);
			UserAgentInfo userAgentInfo = userAgentParsingService.parseUserAgent(userAgent);

			// 3. Build the final, enriched document
			EnrichedClickEvent enrichedEvent = new EnrichedClickEvent();
			enrichedEvent.setShortKey((String) rawEvent.get("shortKey"));
			enrichedEvent.setIpAddress(ipAddress);
			enrichedEvent.setUserAgent(userAgent);
			enrichedEvent.setTimestamp(Instant.ofEpochMilli((Long) rawEvent.get("timestamp")));

			enrichedEvent.setCountry(geoIpInfo.country());
			enrichedEvent.setCity(geoIpInfo.city());
			enrichedEvent.setOs(userAgentInfo.os());
			enrichedEvent.setBrowser(userAgentInfo.browser());

			// 4. Save the document to Elasticsearch
			enrichedClickEventRepository.save(enrichedEvent);
			logger.info("Successfully enriched and saved click event for short key: {}", enrichedEvent.getShortKey());

		} catch (Exception e) {
			logger.error("Error processing message from Kafka", e);
		}
	}
}