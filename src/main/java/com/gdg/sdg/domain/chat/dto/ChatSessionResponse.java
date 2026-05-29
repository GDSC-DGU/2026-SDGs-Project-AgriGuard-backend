package com.gdg.sdg.domain.chat.dto;

import com.gdg.sdg.domain.chat.entity.ChatSession;
import java.time.LocalDateTime;
import java.util.UUID;

public record ChatSessionResponse(
    UUID sessionId,
    String type,
    UUID diagnosisId,
    String lastMessage,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static ChatSessionResponse from(ChatSession session) {
    return new ChatSessionResponse(
        session.getId(),
        session.getType(),
        session.getDiagnosis() != null ? session.getDiagnosis().getId() : null,
        session.getLastMessage(),
        session.getCreatedAt(),
        session.getUpdatedAt());
  }
}
