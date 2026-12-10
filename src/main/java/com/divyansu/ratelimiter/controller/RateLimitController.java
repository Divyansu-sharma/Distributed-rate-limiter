
package com.divyansu.ratelimiter.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.divyansu.ratelimiter.dto.RateLimitResult;
import com.divyansu.ratelimiter.service.algorithm.RateLimiterAlgorithm;

import jakarta.validation.constraints.Min;

@Validated
@RestController
@RequestMapping("/api")
public class RateLimitController {

    private final RateLimiterAlgorithm rateLimiter;

    public RateLimitController(RateLimiterAlgorithm rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testRateLimit(

            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "Limit must be at least 1")
            int limit,

            @RequestParam(defaultValue = "60")
            @Min(value = 1, message = "Window must be at least 1 second")
            int windowSeconds
    ) {

        // Get authenticated client ID from Spring Security
        String clientId = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        RateLimitResult result = rateLimiter.allowRequest(
                clientId,
                limit,
                windowSeconds
        );

        Map<String, Object> response = Map.of(
                "clientId", clientId,
                "allowed", result.isAllowed(),
                "message", result.isAllowed()
                        ? "Request allowed"
                        : "Rate limit exceeded",
                "limit", result.getLimit(),
                "remaining", result.getRemaining(),
                "resetTime", result.getResetTime(),
                "retryAfter", result.getRetryAfter()
        );

        HttpHeaders headers = new HttpHeaders();

        headers.add("X-RateLimit-Limit",
                String.valueOf(result.getLimit()));

        headers.add("X-RateLimit-Remaining",
                String.valueOf(result.getRemaining()));

        headers.add("X-RateLimit-Reset",
                String.valueOf(result.getResetTime()));

        if (!result.isAllowed()) {

            headers.add("Retry-After",
                    String.valueOf(result.getRetryAfter()));

            return new ResponseEntity<>(
                    response,
                    headers,
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }

        return new ResponseEntity<>(
                response,
                headers,
                HttpStatus.OK
        );
    }
}
