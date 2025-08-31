// File: src/main/java/com/shorty/analyticsconsumer/service/GeoIpService.java
package com.shorty.analyticsconsumer.service;

import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import com.shorty.analyticsconsumer.model.GeoIpInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.InetAddress;

@Service
public class GeoIpService {

	private static final Logger logger = LoggerFactory.getLogger(GeoIpService.class);
	private final DatabaseReader geoIpDbReader; // CHANGED: Use the high-level DatabaseReader

	public GeoIpService() throws java.io.IOException {
		logger.info("Loading GeoIP database...");
		try (InputStream dbStream = getClass().getClassLoader().getResourceAsStream("geoip/GeoLite2-City.mmdb")) {
			if (dbStream == null) {
				throw new java.io.IOException("GeoIP database file not found in resources/geoip/GeoLite2-City.mmdb");
			}
			// CHANGED: Instantiate the high-level reader
			this.geoIpDbReader = new DatabaseReader.Builder(dbStream).build();
			logger.info("GeoIP database loaded successfully.");
		}
	}

	public GeoIpInfo enrichLocation(String ipAddress) {
		// Handle null, local, and private IPs gracefully
		if (ipAddress == null || ipAddress.isBlank() || ipAddress.equals("127.0.0.1") || ipAddress.startsWith("172.") || ipAddress.startsWith("192.168.") || ipAddress.startsWith("10.")) {
			return new GeoIpInfo("N/A", "N/A");
		}

		try {
			InetAddress ip = InetAddress.getByName(ipAddress);

			// CHANGED: Use the type-safe city() method to get a structured response
			CityResponse response = geoIpDbReader.city(ip);

			String country = "Unknown";
			if (response != null && response.getCountry() != null && response.getCountry().getName() != null) {
				country = response.getCountry().getName();
			}

			String city = "Unknown";
			if (response != null && response.getCity() != null && response.getCity().getName() != null) {
				city = response.getCity().getName();
			}

			return new GeoIpInfo(country, city);
		} catch (Exception e) {
			logger.warn("Could not resolve GeoIP information for IP: {}. Error: {}", ipAddress, e.getMessage());
			return new GeoIpInfo("Error", "Error");
		}
	}
}