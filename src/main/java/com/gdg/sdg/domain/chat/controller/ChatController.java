package com.gdg.sdg.domain.chat.controller;

import com.gdg.sdg.domain.chat.dto.ChatMessageResponse;
import com.gdg.sdg.domain.chat.dto.ChatSessionCreateRequest;
import com.gdg.sdg.domain.chat.dto.ChatSessionListResponse;
import com.gdg.sdg.domain.chat.dto.ChatSessionResponse;
import com.gdg.sdg.domain.chat.service.ChatService;
import com.gdg.sdg.global.common.ApiResponse;
import com.gdg.sdg.global.resolver.CurrentUserId;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

  private final ChatService chatService;

  @PostMapping("/sessions")
  public ResponseEntity<ApiResponse<ChatSessionResponse>> createSession(
      @CurrentUserId UUID userId, @RequestBody ChatSessionCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.ok(chatService.createSession(userId, request)));
  }

  @GetMapping("/sessions")
  public ResponseEntity<ApiResponse<List<ChatSessionListResponse>>> getSessions(
      @CurrentUserId UUID userId) {
    return ResponseEntity.ok(ApiResponse.ok(chatService.getSessions(userId)));
  }

  @GetMapping("/sessions/{sessionId}/messages")
  public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getMessages(
      @CurrentUserId UUID userId, @PathVariable UUID sessionId) {
    return ResponseEntity.ok(ApiResponse.ok(chatService.getMessages(userId, sessionId)));
  }
}
