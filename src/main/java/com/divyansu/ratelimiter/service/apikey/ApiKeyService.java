
package com.divyansu.ratelimiter.service.apikey;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.divyansu.ratelimiter.security.ApiKeyGenerator;

@Service
public class ApiKeyService {

    private final ApiKeyGenerator apiKeyGenerator;

    private final Map<String, String> apiKeys =
            new ConcurrentHashMap<>();

    public ApiKeyService(ApiKeyGenerator apiKeyGenerator) {
        this.apiKeyGenerator = apiKeyGenerator;
    }

    public String generateApiKey(String clientId) {

        String apiKey = apiKeyGenerator.generateApiKey();

        apiKeys.put(apiKey, clientId);

        return apiKey;
    }

    public String getClientId(String apiKey) {
        return apiKeys.get(apiKey);
    }

    public boolean isValidApiKey(String apiKey) {
        return apiKeys.containsKey(apiKey);
    }
}
