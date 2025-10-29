package com.cwc.dictionary.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    private final ChatClient chatClient;


    public AiService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Sends a user prompt to the configured OpenAI chat model and returns the text.
     */
    public String ask(String userPrompt) {
        // Build a simple single-turn prompt and call the model.
        ChatResponse response = chatClient
                .prompt()                 // start a new prompt
                .user(userPrompt)         // add the user message
                .call()                   // execute the call (synchronous)
                .chatResponse();          // get the full typed response

        // Extract the assistant's first message content (plain text).

        return response.getResult().getOutput().getText();
    }
}
