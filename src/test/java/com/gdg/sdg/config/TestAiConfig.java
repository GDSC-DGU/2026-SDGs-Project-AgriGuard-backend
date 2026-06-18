package com.gdg.sdg.config;

import static org.mockito.Mockito.mock;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestAiConfig {

  @Bean
  @Primary
  public EmbeddingModel embeddingModel() {
    return mock(EmbeddingModel.class);
  }

  @Bean
  @Primary
  public ChatModel chatModel() {
    return mock(ChatModel.class);
  }

  @Bean
  @Primary
  public ChatClient chatClient() {
    return mock(ChatClient.class);
  }

  @Bean
  @Primary
  public ObjectMapper objectMapper() {
    return new ObjectMapper();
  }
}
