package com.bear.studyboard.common.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {

        
        SimpleLoggerAdvisor loggerAdvisor = new SimpleLoggerAdvisor(); 

        
        ChatClient.Builder configurationBuilder = builder.defaultAdvisors(loggerAdvisor);

        return configurationBuilder.build();
    }
}
