package com.gdg.sdg.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

  @Mock private ChatSessionRepository chatSessionRepository;
  @Mock private ChatMessageRepository chatMessageRepository;
  @Mock private UserRepository userRepository;
  @Mock private DiagnosisRepository diagnosisRepository;
  @InjectMocks private ChatService chatService;

  private UUID userId;
  private UUID sessionId;
  private UUID diagnosisId;
  private User user;

  @BeforeEach
  void setUp() {
    userId = UUID.randomUUID();
    sessionId = UUID.randomUUID();
    diagnosisId = UUID.randomUUID();
    user = User.builder().id(userId).name("김농부").build();
  }

  @Nested
  class CreateSession {

    @Test
    void freeChat_success() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(chatSessionRepository.save(any(ChatSession.class)))
          .willAnswer(
              invocation -> {
                ChatSession s = invocation.getArgument(0);
                s.setId(sessionId);
                s.setCreatedAt(LocalDateTime.now());
                s.setUpdatedAt(LocalDateTime.now());
                return s;
              });

      ChatSessionResponse result =
          chatService.createSession(userId, new ChatSessionCreateRequest(null, "free"));

      assertThat(result.sessionId()).isEqualTo(sessionId);
      assertThat(result.type()).isEqualTo("free");
      assertThat(result.diagnosisId()).isNull();
    }

    @Test
    void diagnosisChat_success() {
      Diagnosis diagnosis = Diagnosis.builder().id(diagnosisId).user(user).build();
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(diagnosisRepository.findByIdAndUserId(diagnosisId, userId))
          .willReturn(Optional.of(diagnosis));
      given(chatSessionRepository.save(any(ChatSession.class)))
          .willAnswer(
              invocation -> {
                ChatSession s = invocation.getArgument(0);
                s.setId(sessionId);
                s.setCreatedAt(LocalDateTime.now());
                s.setUpdatedAt(LocalDateTime.now());
                return s;
              });

      ChatSessionResponse result =
          chatService.createSession(userId, new ChatSessionCreateRequest(diagnosisId, "diagnosis"));

      assertThat(result.type()).isEqualTo("diagnosis");
      assertThat(result.diagnosisId()).isEqualTo(diagnosisId);
    }

    @Test
    void defaultType_isFree() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(chatSessionRepository.save(any(ChatSession.class)))
          .willAnswer(
              invocation -> {
                ChatSession s = invocation.getArgument(0);
                s.setId(sessionId);
                s.setCreatedAt(LocalDateTime.now());
                s.setUpdatedAt(LocalDateTime.now());
                return s;
              });

      ChatSessionResponse result =
          chatService.createSession(userId, new ChatSessionCreateRequest(null, null));

      assertThat(result.type()).isEqualTo("free");
    }

    @Test
    void userNotFound_throwsException() {
      given(userRepository.findById(userId)).willReturn(Optional.empty());

      assertThatThrownBy(
              () -> chatService.createSession(userId, new ChatSessionCreateRequest(null, "free")))
          .isInstanceOf(EntityNotFoundException.class);
    }
  }

  @Nested
  class GetSessions {

    @Test
    void returnsList() {
      ChatSession session =
          ChatSession.builder()
              .id(sessionId)
              .user(user)
              .type("free")
              .lastMessage("안녕하세요")
              .createdAt(LocalDateTime.now())
              .updatedAt(LocalDateTime.now())
              .build();
      given(chatSessionRepository.findByUserIdOrderByUpdatedAtDesc(any(), any()))
          .willReturn(new PageImpl<>(List.of(session), PageRequest.of(0, 100), 1));

      List<ChatSessionListResponse> result = chatService.getSessions(userId);

      assertThat(result).hasSize(1);
      assertThat(result.get(0).sessionId()).isEqualTo(sessionId);
      assertThat(result.get(0).type()).isEqualTo("free");
      assertThat(result.get(0).lastMessage()).isEqualTo("안녕하세요");
    }
  }

  @Nested
  class GetMessages {

    @Test
    void returnsMessages() {
      ChatSession session = ChatSession.builder().id(sessionId).user(user).build();
      given(chatSessionRepository.findByIdAndUserId(sessionId, userId))
          .willReturn(Optional.of(session));
      ChatMessage msg =
          ChatMessage.builder()
              .id(UUID.randomUUID())
              .session(session)
              .role("ai")
              .text("안녕하세요!")
              .verified(true)
              .source("농촌진흥청")
              .createdAt(LocalDateTime.now())
              .build();
      given(chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId))
          .willReturn(List.of(msg));

      List<ChatMessageResponse> result = chatService.getMessages(userId, sessionId);

      assertThat(result).hasSize(1);
      assertThat(result.get(0).role()).isEqualTo("ai");
      assertThat(result.get(0).text()).isEqualTo("안녕하세요!");
      assertThat(result.get(0).verified()).isTrue();
    }

    @Test
    void sessionNotFound_throwsException() {
      given(chatSessionRepository.findByIdAndUserId(sessionId, userId))
          .willReturn(Optional.empty());

      assertThatThrownBy(() -> chatService.getMessages(userId, sessionId))
          .isInstanceOf(EntityNotFoundException.class);
    }
  }
}
