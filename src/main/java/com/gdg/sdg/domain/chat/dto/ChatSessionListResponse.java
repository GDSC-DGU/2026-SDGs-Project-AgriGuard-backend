package com.gdg.sdg.domain.chat.dto;

import com.gdg.sdg.domain.chat.entity.ChatSession;
import java.time.LocalDateTime;
import java.util.UUID;

public record ChatSessionListResponse(
    UUID sessionId,
    String type,
    UUID diagnosisId,
    String title,
    String lastMessage,
    LocalDateTime updatedAt) {

  public static ChatSessionListResponse from(ChatSession session) {
    return new ChatSessionListResponse(
        session.getId(),
        session.getType(),
        session.getDiagnosis() != null ? session.getDiagnosis().getId() : null,
        session.getTitle(),
        session.getLastMessage(),
        session.getUpdatedAt());
  }
}
