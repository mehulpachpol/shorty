package com.shorty.shorty.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shorty.shorty.event.UrlClickedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class KafkaProducerService {

	private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
	private static final String TOPIC = "url_clicks";

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final ObjectMapper objectMapper; // For converting objects to JSON

	public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = new ObjectMapper();
	}

	public void sendClickEvent(UrlClickedEvent event) {
		try {
			// Create a simple map to hold the data
			Map<String, Object> data = new HashMap<>();
			data.put("shortKey", event.getShortKey());
			data.put("ipAddress", event.getIpAddress());
			data.put("userAgent", event.getUserAgent());
			data.put("timestamp", System.currentTimeMillis());

			// Convert the map to a JSON string
			String jsonMessage = objectMapper.writeValueAsString(data);

			// Send the JSON message to the "url_clicks" topic
			kafkaTemplate.send(TOPIC, jsonMessage);

			logger.info("Sent click event to Kafka topic '{}': {}", TOPIC, jsonMessage);

		} catch (Exception e) {
			logger.error("Failed to send click event to Kafka", e);
		}
	}
}
