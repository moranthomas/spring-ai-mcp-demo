package com.example.mcpclient.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.stereotype.Service;

import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ChatService {

    private final ChatModel chatModel;

    public ChatService(ChatModel chatModel) {
        this.chatModel = chatModel;
        log.info("ChatService initialized with chat model");
        log.info("✅ Functions auto-registered from application.properties - OpenAI can call MCP server tools!");
    }

    public String chat(String userMessage) {
        log.debug("Processing user message: {}", userMessage);
        log.info("→ Sending to OpenAI (functions auto-registered via application.properties)");

        // Functions are auto-discovered from application.properties:
        // spring.ai.openai.chat.options.functions=getCurrentDateTime,calculator,getWeather,processText
        Prompt prompt = new Prompt(new UserMessage(userMessage));
        ChatResponse response = chatModel.call(prompt);

        String reply = response.getResult().getOutput().getText();
        log.debug("Response: {}", reply);

        return reply;
    }

    public String chatWithSystemPrompt(String userMessage, String systemPrompt) {
        log.debug("Processing user message with system prompt: {}", userMessage);
        log.info("→ Sending to OpenAI (functions auto-registered via application.properties)");

        List<Message> messages = List.of(
            new SystemMessage(systemPrompt),
            new UserMessage(userMessage)
        );

        // Functions are auto-discovered from application.properties
        Prompt prompt = new Prompt(messages);
        ChatResponse response = chatModel.call(prompt);

        String reply = response.getResult().getOutput().getText();
        log.debug("Response: {}", reply);

        return reply;
    }
}

