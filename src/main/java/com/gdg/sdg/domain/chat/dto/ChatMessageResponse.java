package com.gdg.sdg.domain.chat.dto;

import com.gdg.sdg.domain.chat.entity.ChatMessage;
import java.time.LocalDateTime;
import java.util.UUID;

public record ChatMessageResponse(
    UUID id, String role, String text, Boolean verified, String source, LocalDateTime createdAt) {

  public static ChatMessageResponse from(ChatMessage message) {
    return new ChatMessageResponse(
        message.getId(),
        message.getRole(),
        message.getText(),
        message.getVerified(),
        message.getSource(),
        message.getCreatedAt());
  }
}
