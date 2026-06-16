package com.gdg.sdg.global.exception;

public class ServiceException extends BusinessException {

  public ServiceException(ErrorCode errorCode) {
    super(errorCode);
  }
}
