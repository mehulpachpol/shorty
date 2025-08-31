package com.shorty.shorty.service;

import com.shorty.shorty.DTO.ConsumptionDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Arrays;
import java.util.Map;

@Service
public class RateLimitingService {

	@Value("${rate.limit.capacity}")
	private int capacity;

	@Value("${rate.limit.refill-rate-per-minute}")
	private int refillRatePerMinute;

	private final RedisTemplate<String, String> redisTemplate;

	public RateLimitingService(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

	/**
	 * Attempts to consume a token for a given key (IP address).
	 *
	 * @param key The key representing the user (e.g., IP address).
	 * @return A ConsumptionProbe object indicating if the request was allowed and the number of remaining tokens.
	 */
	public ConsumptionDTO tryConsume(String key) {
		String tokenKey = "rate_limit_tokens:" + key;
		String timestampKey = "rate_limit_timestamp:" + key;

		// Atomically get both values from Redis in one network call
		var values = redisTemplate.opsForValue().multiGet(Arrays.asList(tokenKey, timestampKey));
		String currentTokensStr = values.get(0);
		String lastRefillTimestampStr = values.get(1);

		long lastRefillTimestamp = lastRefillTimestampStr == null ? 0 : Long.parseLong(lastRefillTimestampStr);
		double currentTokens = currentTokensStr == null ? capacity : Double.parseDouble(currentTokensStr);

		long now = System.currentTimeMillis();
		long millisSinceLastRefill = now - lastRefillTimestamp;

		// Refill the bucket based on the time elapsed
		if (millisSinceLastRefill > 0) {
			double tokensToAdd = (millisSinceLastRefill / 60000.0) * refillRatePerMinute;
			currentTokens = Math.min(currentTokens + tokensToAdd, capacity);
		}

		// Check if a token can be consumed
		if (currentTokens >= 1) {
			currentTokens -= 1;
			// Save the new state back to Redis
			redisTemplate.opsForValue().multiSet(Map.of(
					tokenKey, String.valueOf(currentTokens),
					timestampKey, String.valueOf(now)
			));
			// Set an expiration on the keys to clean up old users and prevent memory leaks
			redisTemplate.expire(tokenKey, Duration.ofMinutes(2));
			redisTemplate.expire(timestampKey, Duration.ofMinutes(2));
			return ConsumptionDTO.consumed(currentTokens); // Return success with remaining tokens
		} else {
			return ConsumptionDTO.rejected(); // Return rejection
		}
	}
}
