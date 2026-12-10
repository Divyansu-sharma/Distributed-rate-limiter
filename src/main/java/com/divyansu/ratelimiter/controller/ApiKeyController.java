
package com.divyansu.ratelimiter.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.divyansu.ratelimiter.service.apikey.ApiKeyService;

@RestController
@RequestMapping("/api/keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    public ApiKeyController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generateApiKey(
            @RequestParam String clientId
    ) {

        String apiKey = apiKeyService.generateApiKey(clientId);

        Map<String, String> response = Map.of(
                "clientId", clientId,
                "apiKey", apiKey,
                "message", "API key generated successfully"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
