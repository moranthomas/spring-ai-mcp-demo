package com.example.mcpclient.config;

import com.example.mcpclient.service.McpServerProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.Map;
import java.util.function.Function;

/**
 * Configuration that registers MCP server tools as function beans
 * These functions proxy calls to the actual MCP server running on port 8080
 */
@Configuration
@Slf4j
public class ManualMcpClientConfig {

    private final McpServerProxy mcpServerProxy;

    public ManualMcpClientConfig(McpServerProxy mcpServerProxy) {
        this.mcpServerProxy = mcpServerProxy;
        log.info("ManualMcpClientConfig initialized with McpServerProxy");
    }

    /**
     * getCurrentDateTime tool - calls MCP server's getCurrentDateTime function
     */
    @Bean
    @Description("Get the current date and time")
    public Function<Void, String> getCurrentDateTime() {
        return unused -> {
            log.info("🔧 getCurrentDateTime function bean called by OpenAI!");
            return mcpServerProxy.callGetCurrentDateTime();
        };
    }

    /**
     * Calculator tool - calls MCP server's calculator function
     */
    @Bean
    @Description("Add two numbers together and return the result")
    public Function<CalculatorRequest, CalculatorResponse> calculator() {
        return request -> {
            log.info("🔧 calculator function bean called by OpenAI! a={}, b={}", request.a(), request.b());
            Map<String, Object> result = mcpServerProxy.callCalculator(request.a(), request.b());
            return new CalculatorResponse(
                ((Number) result.get("result")).doubleValue(),
                (String) result.get("message")
            );
        };
    }

    /**
     * Weather tool - calls MCP server's getWeather function
     */
    @Bean
    @Description("Get the current weather for a specific city")
    public Function<WeatherRequest, WeatherResponse> getWeather() {
        return request -> {
            log.info("🔧 getWeather function bean called by OpenAI! city={}", request.city());
            Map<String, Object> result = mcpServerProxy.callGetWeather(request.city());
            return new WeatherResponse(
                (String) result.get("city"),
                (String) result.get("weather")
            );
        };
    }

    /**
     * Text processing tool - calls MCP server's processText function
     */
    @Bean
    @Description("Process text with various operations: uppercase, lowercase, reverse, or get length")
    public Function<TextRequest, TextResponse> processText() {
        return request -> {
            log.info("🔧 processText function bean called by OpenAI! operation={}, text={}", request.operation(), request.text());
            Map<String, Object> result = mcpServerProxy.callProcessText(request.text(), request.operation());
            return new TextResponse((String) result.get("result"));
        };
    }

    // Request/Response records matching the MCP server
    public record CalculatorRequest(
        @Description("The first number to add") double a,
        @Description("The second number to add") double b
    ) {}

    public record CalculatorResponse(double result, String message) {}

    public record WeatherRequest(
        @Description("The name of the city to get weather for") String city
    ) {}

    public record WeatherResponse(String city, String weather) {}

    public record TextRequest(
        @Description("The text to process") String text,
        @Description("The operation to perform: uppercase, lowercase, reverse, or length") String operation
    ) {}

    public record TextResponse(String result) {}
}

