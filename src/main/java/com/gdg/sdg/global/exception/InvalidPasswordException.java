package com.gdg.sdg.global.exception;

public class InvalidPasswordException extends BusinessException {

  public InvalidPasswordException() {
    super(ErrorCode.INVALID_PASSWORD);
  }
}
