package com.shorty.shorty.interceptor;

import com.shorty.shorty.DTO.ConsumptionDTO;
import com.shorty.shorty.service.RateLimitingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitingInterceptor implements HandlerInterceptor {

	@Autowired
	private RateLimitingService rateLimitingService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
		String ipAddress = request.getRemoteAddr();

		// Call the service to check the rate limit status
		ConsumptionDTO probe = rateLimitingService.tryConsume(ipAddress);

		if (probe.isConsumed()) {
			// If the request is allowed, add the header with the remaining tokens
			response.addHeader("X-Rate-Limit-Remaining", String.valueOf((int) probe.getRemainingTokens()));
			return true; // Proceed with the request
		} else {
			// If the request is denied, send an error response
			response.sendError(HttpStatus.TOO_MANY_REQUESTS.value(), "You have exhausted your API request quota.");
			return false; // Block the request
		}
	}
}
