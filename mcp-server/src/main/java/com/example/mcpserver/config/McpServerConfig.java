package com.example.mcpserver.config;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDateTime;
import java.util.function.Function;

@Configuration
public class McpServerConfig {

    /**
     * Calculator tool - adds two numbers together
     */
    @Bean
    @Tool
    @Description("Add two numbers together and return the result")
    public Function<CalculatorRequest, CalculatorResponse> calculator() {
        return request -> {
            double result = request.a() + request.b();
            return new CalculatorResponse(result, "Successfully added " + request.a() + " + " + request.b());
        };
    }

    @Tool(description = "Get the current date and time in the user's timezone")
    String getCurrentDateTime() {
        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

    /**
     * Weather tool - retrieves weather for a city
     */
    @Bean
    @Description("Get the current weather for a specific city")
    public Function<WeatherRequest, WeatherResponse> getWeather() {
        return request -> {
            // Simulate weather data
            String weather = switch (request.city().toLowerCase()) {
                case "london" -> "Cloudy, 15°C";
                case "new york" -> "Sunny, 22°C";
                case "tokyo" -> "Rainy, 18°C";
                case "paris" -> "Partly cloudy, 17°C";
                default -> "Weather data not available for " + request.city();
            };

            return new WeatherResponse(request.city(), weather);
        };
    }

    /**
     * Text processing tool - performs various text operations
     */
    @Bean
    @Description("Process text with various operations: uppercase, lowercase, reverse, or get length")
    public Function<TextRequest, TextResponse> processText() {
        return request -> {
            String processed = switch (request.operation().toLowerCase()) {
                case "uppercase" -> request.text().toUpperCase();
                case "lowercase" -> request.text().toLowerCase();
                case "reverse" -> new StringBuilder(request.text()).reverse().toString();
                case "length" -> "Text length: " + request.text().length();
                default -> "Unknown operation: " + request.operation();
            };

            return new TextResponse(processed);
        };
    }

    // Request/Response records with descriptions
    public record CalculatorRequest(
        @Description("The first number to add") double a,
        @Description("The second number to add") double b
    ) {}

    public record CalculatorResponse(
        @Description("The sum of the two numbers") double result,
        @Description("A message describing the operation") String message
    ) {}

    public record WeatherRequest(
        @Description("The name of the city to get weather for") String city
    ) {}

    public record WeatherResponse(
        @Description("The city name") String city,
        @Description("The current weather conditions") String weather
    ) {}

    public record TextRequest(
        @Description("The text to process") String text,
        @Description("The operation to perform: uppercase, lowercase, reverse, or length") String operation
    ) {}

    public record TextResponse(
        @Description("The processed text result") String result
    ) {}
}


