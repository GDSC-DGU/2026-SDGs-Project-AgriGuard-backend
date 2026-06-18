package com.gdg.sdg.domain.chat.service;

import com.gdg.sdg.domain.chat.entity.ChatMessage;
import com.gdg.sdg.domain.chat.entity.ChatSession;
import com.gdg.sdg.domain.chat.repository.ChatMessageRepository;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.ServiceException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiChatService {

  private final ChatClient chatClient;
  private final RagService ragService;
  private final ChatMessageRepository chatMessageRepository;
  private final DiagnosisResultRepository diagnosisResultRepository;

  public String generateResponse(ChatSession session, String userMessage) {
    try {
      StringBuilder contextBuilder = new StringBuilder();

      // 1. 진단 컨텍스트 구축
      if (session.getDiagnosis() != null) {
        List<DiagnosisResult> results =
            diagnosisResultRepository.findByDiagnosisIdOrderByRankAsc(
                session.getDiagnosis().getId());

        if (!results.isEmpty()) {
          contextBuilder.append("진단 정보:\n");
          contextBuilder
              .append("작물: ")
              .append(session.getDiagnosis().getCrop().getName())
              .append("\n");

          DiagnosisResult topResult = results.get(0);
          contextBuilder
              .append("진단 병명: ")
              .append(topResult.getDiseaseNameKr())
              .append(" (")
              .append(topResult.getDiseaseName())
              .append(")\n");
          contextBuilder
              .append("심각도: ")
              .append(topResult.getSeverity())
              .append("\n");
          contextBuilder
              .append("신뢰도: ")
              .append(topResult.getConfidence())
              .append("%\n\n");

          // 2. RAG 컨텍스트 추가
          String ragContext = ragService.retrieveContext(userMessage, topResult.getDiseaseName());
          if (!ragContext.isEmpty()) {
            contextBuilder.append(ragContext);
          }
        }
      }

      // 3. 최근 대화 이력 추가
      List<ChatMessage> recentMessages =
          chatMessageRepository.findTop20BySessionIdOrderByCreatedAtDesc(session.getId());

      if (!recentMessages.isEmpty()) {
        contextBuilder.append("최근 대화:\n");
        for (int i = recentMessages.size() - 1; i >= 0; i--) {
          ChatMessage msg = recentMessages.get(i);
          contextBuilder
              .append(msg.getRole().equals("user") ? "사용자" : "AI")
              .append(": ")
              .append(msg.getText())
              .append("\n");
        }
        contextBuilder.append("\n");
      }

      // 4. ChatClient 호출
      String response =
          chatClient
              .prompt()
              .user(
                  userSpec -> {
                    if (contextBuilder.length() > 0) {
                      userSpec.text(contextBuilder.toString() + "\n질문: " + userMessage);
                    } else {
                      userSpec.text(userMessage);
                    }
                  })
              .call()
              .content();

      return response;

    } catch (Exception e) {
      log.error("AI 응답 생성 실패", e);
      throw new ServiceException(ErrorCode.AI_RESPONSE_FAILED);
    }
  }
}
