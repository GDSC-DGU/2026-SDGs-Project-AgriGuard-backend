package com.gdg.sdg.domain.chat.service;

import com.gdg.sdg.domain.chat.dto.ChatMessageRequest;
import com.gdg.sdg.domain.chat.dto.ChatMessageResponse;
import com.gdg.sdg.domain.chat.dto.ChatSessionCreateRequest;
import com.gdg.sdg.domain.chat.dto.ChatSessionListResponse;
import com.gdg.sdg.domain.chat.dto.ChatSessionResponse;
import com.gdg.sdg.domain.chat.entity.ChatMessage;
import com.gdg.sdg.domain.chat.entity.ChatSession;
import com.gdg.sdg.domain.chat.repository.ChatMessageRepository;
import com.gdg.sdg.domain.chat.repository.ChatSessionRepository;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.ErrorCode;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatService {

  private final ChatSessionRepository chatSessionRepository;
  private final ChatMessageRepository chatMessageRepository;
  private final UserRepository userRepository;
  private final DiagnosisRepository diagnosisRepository;
  private final AiChatService aiChatService;

  @Transactional
  public ChatSessionResponse createSession(UUID userId, ChatSessionCreateRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

    Diagnosis diagnosis = null;
    if (request.diagnosisId() != null) {
      diagnosis =
          diagnosisRepository
              .findByIdAndUserId(request.diagnosisId(), userId)
              .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND));
    }

    ChatSession session =
        ChatSession.builder()
            .user(user)
            .diagnosis(diagnosis)
            .type(request.type() != null ? request.type() : "free")
            .build();

    chatSessionRepository.save(session);
    return ChatSessionResponse.from(session);
  }

  public List<ChatSessionListResponse> getSessions(UUID userId) {
    return chatSessionRepository
        .findByUserIdOrderByUpdatedAtDesc(userId, PageRequest.of(0, 100))
        .getContent()
        .stream()
        .map(ChatSessionListResponse::from)
        .toList();
  }

  public List<ChatMessageResponse> getMessages(UUID userId, UUID sessionId) {
    chatSessionRepository
        .findByIdAndUserId(sessionId, userId)
        .orElseThrow(() -> new EntityNotFoundException(ErrorCode.CHAT_SESSION_NOT_FOUND));

    return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId).stream()
        .map(ChatMessageResponse::from)
        .toList();
  }

  @Transactional
  public ChatMessageResponse sendMessage(UUID userId, UUID sessionId, ChatMessageRequest request) {
    ChatSession session =
        chatSessionRepository
            .findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.CHAT_SESSION_NOT_FOUND));

    ChatMessage userMessage =
        ChatMessage.builder()
            .session(session)
            .role("user")
            .text(request.message())
            .verified(false)
            .build();
    chatMessageRepository.save(userMessage);

    String aiResponse = aiChatService.generateResponse(session, request.message());

    ChatMessage assistantMessage =
        ChatMessage.builder()
            .session(session)
            .role("assistant")
            .text(aiResponse)
            .verified(true)
            .build();
    chatMessageRepository.save(assistantMessage);

    chatSessionRepository.updateLastMessage(sessionId, aiResponse);

    return ChatMessageResponse.from(assistantMessage);
  }
}
