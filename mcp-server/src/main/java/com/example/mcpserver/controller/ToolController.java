package com.example.mcpserver.controller;

import com.example.mcpserver.config.McpServerConfig.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.function.Function;

/**
 * REST controller to expose MCP tools via HTTP endpoints
 * This allows the MCP client to call tools without using SSE/MCP protocol
 */
@RestController
@RequestMapping("/tools")
@Slf4j
public class ToolController {

    private final ApplicationContext applicationContext;

    public ToolController(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * Calculator tool endpoint
     */
    @PostMapping("/calculator")
    public CalculatorResponse calculator(@RequestBody CalculatorRequest request) {
        log.info("Calculator tool called: {} + {}", request.a(), request.b());
        @SuppressWarnings("unchecked")
        Function<CalculatorRequest, CalculatorResponse> calculatorBean =
            (Function<CalculatorRequest, CalculatorResponse>) applicationContext.getBean("calculator");
        return calculatorBean.apply(request);
    }

    /**
     * getCurrentDateTime tool endpoint
     */
    @PostMapping("/getCurrentDateTime")
    @GetMapping("/getCurrentDateTime")
    public String getCurrentDateTime() {
        log.info("getCurrentDateTime tool called");
        return LocalDateTime.now(ZoneId.systemDefault()).toString();
    }

    /**
     * Weather tool endpoint
     */
    @PostMapping("/getWeather")
    public WeatherResponse getWeather(@RequestBody WeatherRequest request) {
        log.info("getWeather tool called for city: {}", request.city());
        @SuppressWarnings("unchecked")
        Function<WeatherRequest, WeatherResponse> weatherBean =
            (Function<WeatherRequest, WeatherResponse>) applicationContext.getBean("getWeather");
        return weatherBean.apply(request);
    }

    /**
     * Text processing tool endpoint
     */
    @PostMapping("/processText")
    public TextResponse processText(@RequestBody TextRequest request) {
        log.info("processText tool called: {} on '{}'", request.operation(), request.text());
        @SuppressWarnings("unchecked")
        Function<TextRequest, TextResponse> processTextBean =
            (Function<TextRequest, TextResponse>) applicationContext.getBean("processText");
        return processTextBean.apply(request);
    }

    /**
     * List all available tools
     */
    @GetMapping("/list")
    public String[] listTools() {
        return new String[] {
            "calculator",
            "getCurrentDateTime",
            "getWeather",
            "processText"
        };
    }
}

