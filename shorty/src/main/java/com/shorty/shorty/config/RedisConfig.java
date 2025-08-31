package com.shorty.shorty.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

@Configuration
public class RedisConfig {

	// These values will be injected from the environment variables in docker-compose.yml
	@Value("${spring.redis.host}")
	private String redisHost;

	@Value("${spring.redis.port}")
	private int redisPort;

	@Bean
	public LettuceConnectionFactory redisConnectionFactory() {
		// Create a Redis configuration object using the injected values
		RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(redisHost, redisPort);

		// Create and return the connection factory that RedisTemplate will use
		return new LettuceConnectionFactory(config);
	}
}
