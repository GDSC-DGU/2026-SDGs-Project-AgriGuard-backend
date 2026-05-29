package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import java.math.BigDecimal;

public record LesionArea(BigDecimal x, BigDecimal y, BigDecimal w, BigDecimal h) {

  public static LesionArea from(DiagnosisResult result) {
    if (result.getLesionX() == null) {
      return null;
    }
    return new LesionArea(
        result.getLesionX(), result.getLesionY(), result.getLesionW(), result.getLesionH());
  }
}
