package com.gdg.sdg.global.exception;

public class EntityNotFoundException extends BusinessException {

  public EntityNotFoundException(ErrorCode errorCode) {
    super(errorCode);
  }
}
