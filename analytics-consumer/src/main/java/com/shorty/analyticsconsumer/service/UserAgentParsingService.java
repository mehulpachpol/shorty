// File: src/main/java/com/shorty/analyticsconsumer/service/UserAgentParsingService.java
package com.shorty.analyticsconsumer.service;

import com.shorty.analyticsconsumer.model.UserAgentInfo;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserAgentParsingService {

	private static final Logger logger = LoggerFactory.getLogger(UserAgentParsingService.class);
	private final UserAgentAnalyzer uaa;

	public UserAgentParsingService() {
		// Create an instance of the User-Agent Analyzer.
		// The builder is explicit and handles initialization robustly.
		this.uaa = UserAgentAnalyzer
				.newBuilder()
				.hideMatcherLoadStats() // Suppresses startup logging
				.withCache(10000)       // Sets a cache size for performance
				.build();
		logger.info("Yauaa User-Agent parser initialized successfully.");
	}

	public UserAgentInfo parseUserAgent(String userAgentString) {
		if (userAgentString == null || userAgentString.isEmpty()) {
			return new UserAgentInfo("Unknown", "Unknown");
		}

		try {
			// Parse the string to get a structured result
			UserAgent agent = uaa.parse(userAgentString);

			// Get the specific fields we care about
			String os = agent.getValue(UserAgent.OPERATING_SYSTEM_NAME);
			String browser = agent.getValue(UserAgent.AGENT_NAME);

			return new UserAgentInfo(os, browser);
		} catch (Exception e) {
			logger.warn("Could not parse User-Agent string: {}", userAgentString, e);
			return new UserAgentInfo("Error", "Error");
		}
	}
}