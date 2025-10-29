package com.cwc.dictionary.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;

@Configuration
public class AiConfig {

    /**
     * ChatClient is a high-level, fluent client provided by Spring AI.
     * We build it from the auto-configured builder so it picks up your properties.
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
