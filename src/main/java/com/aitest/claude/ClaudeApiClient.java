package com.aitest.claude;

import com.aitest.claude.model.ClaudeRequest;
import com.aitest.claude.model.ClaudeResponse;
import com.aitest.config.TestConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * HTTP client for the Anthropic Messages API.
 * Handles serialization, authentication headers, and error handling.
 */
public class ClaudeApiClient {

    private static final Logger log = LoggerFactory.getLogger(ClaudeApiClient.class);
    private static final MediaType JSON = MediaType.get("application/json");

    private final OkHttpClient httpClient;
    private final ObjectMapper mapper;
    private final TestConfig config;

    public ClaudeApiClient(TestConfig config) {
        this.config = config;
        this.mapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    }

    public ClaudeResponse sendMessage(ClaudeRequest request) {
        try {
            String requestJson = mapper.writeValueAsString(request);
            log.debug("Claude API request: {}", requestJson);

            Request httpRequest = new Request.Builder()
                .url(TestConfig.CLAUDE_API_URL)
                .addHeader("x-api-key", config.getAnthropicApiKey())
                .addHeader("anthropic-version", TestConfig.ANTHROPIC_VERSION)
                .addHeader("content-type", "application/json")
                .post(RequestBody.create(requestJson, JSON))
                .build();

            try (Response httpResponse = httpClient.newCall(httpRequest).execute()) {
                String responseBody = httpResponse.body() != null ? httpResponse.body().string() : "";
                log.debug("Claude API response [{}]: {}", httpResponse.code(), responseBody);

                if (!httpResponse.isSuccessful()) {
                    throw new ClaudeApiException(
                        "Claude API returned HTTP " + httpResponse.code() + ": " + responseBody,
                        httpResponse.code()
                    );
                }

                return mapper.readValue(responseBody, ClaudeResponse.class);
            }
        } catch (IOException e) {
            throw new ClaudeApiException("Failed to communicate with Claude API: " + e.getMessage(), e);
        }
    }

    public static class ClaudeApiException extends RuntimeException {
        private final int statusCode;

        public ClaudeApiException(String message, int statusCode) {
            super(message);
            this.statusCode = statusCode;
        }

        public ClaudeApiException(String message, Throwable cause) {
            super(message, cause);
            this.statusCode = -1;
        }

        public int getStatusCode() { return statusCode; }
    }
}
