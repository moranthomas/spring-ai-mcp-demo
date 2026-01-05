package com.example.mcpclient.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Proxy service that calls the MCP Server's tools via REST/HTTP
 */
@Service
@Slf4j
public class McpServerProxy {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public McpServerProxy() {
        this.restClient = RestClient.builder()
            .baseUrl("http://localhost:8080")
            .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Call the calculator tool on the MCP server
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> callCalculator(double a, double b) {
        log.info("Calling MCP server calculator: {} + {}", a, b);
        try {
            Map<String, Object> request = Map.of("a", a, "b", b);

            String response = restClient.post()
                .uri("/tools/calculator")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("Error calling MCP server calculator", e);
            return Map.of("error", e.getMessage());
        }
    }

    /**
     * Call the getCurrentDateTime tool on the MCP server
     */
    public String callGetCurrentDateTime() {
        log.info("Calling MCP server getCurrentDateTime");
        try {
            return restClient.post()
                .uri("/tools/getCurrentDateTime")
                .retrieve()
                .body(String.class);
        } catch (Exception e) {
            log.error("Error calling MCP server getCurrentDateTime", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Call the getWeather tool on the MCP server
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> callGetWeather(String city) {
        log.info("Calling MCP server getWeather for city: {}", city);
        try {
            Map<String, Object> request = Map.of("city", city);

            String response = restClient.post()
                .uri("/tools/getWeather")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("Error calling MCP server getWeather", e);
            return Map.of("error", e.getMessage());
        }
    }

    /**
     * Call the processText tool on the MCP server
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> callProcessText(String text, String operation) {
        log.info("Calling MCP server processText: {} on '{}'", operation, text);
        try {
            Map<String, Object> request = Map.of("text", text, "operation", operation);

            String response = restClient.post()
                .uri("/tools/processText")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            log.error("Error calling MCP server processText", e);
            return Map.of("error", e.getMessage());
        }
    }
}

