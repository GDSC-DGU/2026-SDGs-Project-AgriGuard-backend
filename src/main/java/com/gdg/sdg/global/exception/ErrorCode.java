package com.gdg.sdg.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
  // Common
  INVALID_INPUT(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력입니다."),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C002", "서버 내부 오류가 발생했습니다."),

  // Auth
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "A001", "인증이 필요합니다."),
  INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "A002", "계정 정보가 올바르지 않습니다."),
  INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "A003", "유효하지 않은 리프레시 토큰입니다."),
  EXPIRED_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "A004", "만료된 리프레시 토큰입니다."),

  // User
  USER_NOT_FOUND(HttpStatus.UNAUTHORIZED, "U001", "계정 정보가 올바르지 않습니다."),
  DUPLICATE_EMAIL(HttpStatus.CONFLICT, "U002", "이미 존재하는 이메일입니다."),

  // Crop
  CROP_NOT_FOUND(HttpStatus.NOT_FOUND, "CR001", "작물을 찾을 수 없습니다."),

  // Diagnosis
  DIAGNOSIS_NOT_FOUND(HttpStatus.NOT_FOUND, "D001", "진단 기록을 찾을 수 없습니다."),

  // Chat
  CHAT_SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "CH001", "채팅 세션을 찾을 수 없습니다."),
  AI_RESPONSE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "CH002", "AI 응답 생성에 실패했습니다."),
  AI_SERVICE_UNAVAILABLE(
      HttpStatus.SERVICE_UNAVAILABLE, "CH003", "AI 서비스가 일시적으로 응답하지 않습니다. 잠시 후 다시 시도해 주세요."),
  AI_REQUEST_INVALID(HttpStatus.INTERNAL_SERVER_ERROR, "CH004", "AI 요청 처리 중 오류가 발생했습니다.");

  private final HttpStatus httpStatus;
  private final String code;
  private final String message;
}
