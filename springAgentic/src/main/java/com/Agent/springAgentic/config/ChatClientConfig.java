package com.Agent.springAgentic.config;

import com.Agent.springAgentic.client.CodeReviewClient;
import com.Agent.springAgentic.client.OpsClient;
import com.Agent.springAgentic.client.OpsRouterClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    public OpsRouterClient opsRouterClient(OpenAiChatClient chatClient) {
        return prompt -> {
            ChatResponse response = chatClient.call(new Prompt(new UserMessage(prompt)));
            return response.getResult().getOutput().getContent();
        };
    }

    @Bean
    public OpsClient opsClient(OpenAiChatClient chatClient) {
        return prompt -> {
            ChatResponse response = chatClient.call(new Prompt(new UserMessage(prompt)));
            return response.getResult().getOutput().getContent();
        };
    }

    @Bean
    public CodeReviewClient codeReviewClient(OpenAiChatClient chatClient) {
        return prompt -> {
            ChatResponse response = chatClient.call(new Prompt(new UserMessage(prompt)));
            return response.getResult().getOutput().getContent();
        };
    }
}
