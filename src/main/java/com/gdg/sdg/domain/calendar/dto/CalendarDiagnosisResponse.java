package com.gdg.sdg.domain.calendar.dto;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import java.math.BigDecimal;
import java.util.UUID;

public record CalendarDiagnosisResponse(
    UUID id,
    String cropName,
    String diseaseName,
    String severity,
    String imageUrl,
    BigDecimal confidence,
    String location) {

  public static CalendarDiagnosisResponse from(Diagnosis diagnosis, DiagnosisResult topResult) {
    return new CalendarDiagnosisResponse(
        diagnosis.getId(),
        diagnosis.getCrop().getName(),
        topResult != null ? topResult.getDiseaseNameKr() : null,
        diagnosis.getPrimarySeverity(),
        diagnosis.getImageUrl(),
        topResult != null ? topResult.getConfidence() : null,
        diagnosis.getLocation());
  }
}
