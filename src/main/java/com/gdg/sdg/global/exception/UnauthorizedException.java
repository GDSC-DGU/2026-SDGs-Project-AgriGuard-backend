package com.gdg.sdg.global.exception;

public class UnauthorizedException extends BusinessException {

  public UnauthorizedException() {
    super(ErrorCode.UNAUTHORIZED);
  }
}
