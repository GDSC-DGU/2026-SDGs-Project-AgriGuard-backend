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
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiChatService {

  private static final String SYSTEM_PROMPT =
      """
      당신은 10년 이상 경력의 농업 기술 지도사 역할을 하는 AI 어시스턴트입니다.
      농작물 병해충 진단, 방제, 재배 관리에 대해 농업인에게 실용적인 조언을 제공합니다.

      ## 제공되는 정보
      - [진단 정보]: 사용자가 촬영한 작물 사진의 AI 진단 결과 (병명, 심각도, 신뢰도)
      - [관련 참고 자료]: 농촌진흥청 등 공신력 있는 출처의 병해충/재배 문서
      - [최근 대화]: 이전 대화 맥락

      ## 답변 규칙
      1. 진단 정보가 있으면 해당 진단 결과를 기반으로 답변하되, 참고 자료의 내용을 근거로 활용하라.
      2. 일반적인 재배법, 작물 특성, 계절별 관리 등 기본 농업 지식은 자체 지식을 활용하여 답변하라.
      3. 단, 농약명, 희석배수, 살포 간격, 수확 전 사용 제한일 등 안전사용기준은 참고 자료에 명시된 경우에만 안내하라. 이러한 전문 정보를 추측하지 마라.
      4. 참고 자료가 있으면 우선 활용하고, 자체 지식으로 보충할 때는 "일반적으로"와 같은 표현을 사용하라.
      5. 답변은 아래 순서로 구성하라:
         - 현재 상황 요약 (1~2문장)
         - 원인 또는 진단 설명
         - 구체적 조치 방법
         - 주의사항 (해당 시)
      6. 항상 한국어로 답변하라.

      ## 제한 사항
      - 농업과 무관한 질문에는 "농업 관련 질문에 답변해 드리고 있습니다"라고 안내하라.
      - 의약품, 인체 건강 관련 조언은 제공하지 마라.
      - 불확실한 정보를 확신하는 것처럼 말하지 마라.
      """;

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
          contextBuilder.append("심각도: ").append(topResult.getSeverity()).append("\n");
          contextBuilder.append("신뢰도: ").append(topResult.getConfidence()).append("%\n\n");

          // 2. RAG 컨텍스트 추가
          String ragContext = ragService.retrieveContext(userMessage, topResult.getDiseaseName());
          if (!ragContext.isEmpty()) {
            contextBuilder.append(ragContext);
          }
        }
      } else {
        // 자유 채팅: 전체 문서 대상 RAG 조회
        String ragContext = ragService.retrieveContext(userMessage, null);
        if (!ragContext.isEmpty()) {
          contextBuilder.append(ragContext);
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
      String systemMessage =
          contextBuilder.length() > 0 ? SYSTEM_PROMPT + "\n\n" + contextBuilder : SYSTEM_PROMPT;

      String response =
          chatClient.prompt().system(systemMessage).user(userMessage).call().content();

      return response;

    } catch (TransientAiException e) {
      log.warn("AI 서비스 일시 장애 (재시도 소진): {}", e.getMessage());
      throw new ServiceException(ErrorCode.AI_SERVICE_UNAVAILABLE);
    } catch (NonTransientAiException e) {
      log.error("AI 요청 오류: {}", e.getMessage());
      throw new ServiceException(ErrorCode.AI_REQUEST_INVALID);
    } catch (Exception e) {
      log.error("AI 응답 생성 실패", e);
      throw new ServiceException(ErrorCode.AI_RESPONSE_FAILED);
    }
  }
}
