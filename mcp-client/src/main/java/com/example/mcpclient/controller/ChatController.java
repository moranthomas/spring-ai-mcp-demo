package com.example.mcpclient.controller;

import com.example.mcpclient.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("Received chat request: {}", request.message());

        try {
            String response = chatService.chat(request.message());
            return ResponseEntity.ok(new ChatResponse(response, "success"));
        } catch (Exception e) {
            log.error("Error processing chat request", e);
            return ResponseEntity.internalServerError()
                    .body(new ChatResponse("Error: " + e.getMessage(), "error"));
        }
    }

    @PostMapping("/with-system-prompt")
    public ResponseEntity<ChatResponse> chatWithSystemPrompt(@RequestBody ChatRequestWithSystem request) {
        log.info("Received chat request with system prompt: {}", request.message());

        try {
            String response = chatService.chatWithSystemPrompt(request.message(), request.systemPrompt());
            return ResponseEntity.ok(new ChatResponse(response, "success"));
        } catch (Exception e) {
            log.error("Error processing chat request", e);
            return ResponseEntity.internalServerError()
                    .body(new ChatResponse("Error: " + e.getMessage(), "error"));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "mcp-client"
        ));
    }

    // Request/Response records
    public record ChatRequest(String message) {}
    public record ChatRequestWithSystem(String message, String systemPrompt) {}
    public record ChatResponse(String response, String status) {}
}

