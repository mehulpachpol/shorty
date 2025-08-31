package com.shorty.shorty.service;

import com.shorty.shorty.event.UrlClickedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

	private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);

	private final KafkaProducerService kafkaProducerService; // <-- INJECT KAFKA PRODUCER

	public AnalyticsService(KafkaProducerService kafkaProducerService) {
		this.kafkaProducerService = kafkaProducerService;
	}

	/**
	 * Asynchronously listens for a UrlClickedEvent and passes it to the
	 * KafkaProducerService to be sent to the Kafka stream.
	 */
	@Async
	@EventListener
	public void handleUrlClickedEvent(UrlClickedEvent event) {
		logger.info("AnalyticsService received an event for short key: {}", event.getShortKey());

		// Hand off the event to the producer service.
		kafkaProducerService.sendClickEvent(event);
	}
}