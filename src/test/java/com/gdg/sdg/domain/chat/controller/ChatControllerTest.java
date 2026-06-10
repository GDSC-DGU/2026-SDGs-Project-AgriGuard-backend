package com.gdg.sdg.domain.chat.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gdg.sdg.domain.chat.dto.ChatMessageResponse;
import com.gdg.sdg.domain.chat.dto.ChatSessionListResponse;
import com.gdg.sdg.domain.chat.dto.ChatSessionResponse;
import com.gdg.sdg.domain.chat.service.ChatService;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.config.WebMvcConfig;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.GlobalExceptionHandler;
import com.gdg.sdg.global.jwt.JwtProvider;
import com.gdg.sdg.global.resolver.CurrentUserIdResolver;
import com.gdg.sdg.global.security.CustomUserDetailsService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ChatController.class)
@Import({CurrentUserIdResolver.class, WebMvcConfig.class, GlobalExceptionHandler.class})
@WithMockUser
class ChatControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private ChatService chatService;
  @MockitoBean private JwtProvider jwtProvider;
  @MockitoBean private CustomUserDetailsService userDetailsService;
  @MockitoBean private UserRepository userRepository;

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID SESSION_ID = UUID.randomUUID();

  @BeforeEach
  void setUp() {
    given(userRepository.findByEmail(any()))
        .willReturn(
            Optional.of(
                User.builder()
                    .id(USER_ID)
                    .email("user")
                    .passwordHash("hash")
                    .name("test")
                    .build()));
  }

  @Test
  void createSession_returns201() throws Exception {
    given(chatService.createSession(eq(USER_ID), any()))
        .willReturn(
            new ChatSessionResponse(
                SESSION_ID, "free", null, null, LocalDateTime.now(), LocalDateTime.now()));

    mockMvc
        .perform(
            post("/chat/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"free\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.sessionId").value(SESSION_ID.toString()))
        .andExpect(jsonPath("$.data.type").value("free"));
  }

  @Test
  void createSession_withDiagnosis_returns201() throws Exception {
    UUID diagnosisId = UUID.randomUUID();
    given(chatService.createSession(eq(USER_ID), any()))
        .willReturn(
            new ChatSessionResponse(
                SESSION_ID,
                "diagnosis",
                diagnosisId,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()));

    mockMvc
        .perform(
            post("/chat/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"diagnosisId\":\"" + diagnosisId + "\",\"type\":\"diagnosis\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.type").value("diagnosis"))
        .andExpect(jsonPath("$.data.diagnosisId").value(diagnosisId.toString()));
  }

  @Test
  void getSessions_returns200() throws Exception {
    given(chatService.getSessions(USER_ID))
        .willReturn(
            List.of(
                new ChatSessionListResponse(
                    SESSION_ID, "free", null, "자유 상담", "안녕하세요", LocalDateTime.now())));

    mockMvc
        .perform(get("/chat/sessions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].sessionId").value(SESSION_ID.toString()))
        .andExpect(jsonPath("$.data[0].lastMessage").value("안녕하세요"));
  }

  @Test
  void getMessages_returns200() throws Exception {
    given(chatService.getMessages(USER_ID, SESSION_ID))
        .willReturn(
            List.of(
                new ChatMessageResponse(
                    UUID.randomUUID(), "ai", "안녕하세요!", true, "농촌진흥청", LocalDateTime.now())));

    mockMvc
        .perform(get("/chat/sessions/{id}/messages", SESSION_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].role").value("ai"))
        .andExpect(jsonPath("$.data[0].text").value("안녕하세요!"))
        .andExpect(jsonPath("$.data[0].verified").value(true));
  }

  @Test
  void getMessages_sessionNotFound_returns404() throws Exception {
    given(chatService.getMessages(USER_ID, SESSION_ID))
        .willThrow(new EntityNotFoundException(ErrorCode.CHAT_SESSION_NOT_FOUND));

    mockMvc
        .perform(get("/chat/sessions/{id}/messages", SESSION_ID))
        .andExpect(status().isNotFound());
  }

  @Test
  void sendMessage_returns201() throws Exception {
    UUID messageId = UUID.randomUUID();
    given(chatService.sendMessage(eq(USER_ID), eq(SESSION_ID), any()))
        .willReturn(
            new ChatMessageResponse(
                messageId, "user", "탄저병이면 당장 약을 써야 하나요?", false, null, LocalDateTime.now()));

    mockMvc
        .perform(
            post("/chat/sessions/{id}/messages", SESSION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"탄저병이면 당장 약을 써야 하나요?\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.id").value(messageId.toString()))
        .andExpect(jsonPath("$.data.role").value("user"))
        .andExpect(jsonPath("$.data.text").value("탄저병이면 당장 약을 써야 하나요?"));
  }

  @Test
  void sendMessage_sessionNotFound_returns404() throws Exception {
    given(chatService.sendMessage(eq(USER_ID), eq(SESSION_ID), any()))
        .willThrow(new EntityNotFoundException(ErrorCode.CHAT_SESSION_NOT_FOUND));

    mockMvc
        .perform(
            post("/chat/sessions/{id}/messages", SESSION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"테스트\"}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void sendMessage_emptyMessage_returns400() throws Exception {
    mockMvc
        .perform(
            post("/chat/sessions/{id}/messages", SESSION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithAnonymousUser
  void createSession_noHeader_returns401() throws Exception {
    mockMvc
        .perform(
            post("/chat/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"free\"}"))
        .andExpect(status().isUnauthorized());
  }
}
