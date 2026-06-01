package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record DiagnosisListResponse(
    UUID id,
    String cropName,
    String imageUrl,
    String diseaseName,
    BigDecimal confidence,
    String severity,
    String treatmentStatus,
    LocalDateTime diagnosedAt,
    WeatherInfo weather,
    String description,
    LesionArea lesionArea) {

  public static DiagnosisListResponse from(Diagnosis diagnosis, DiagnosisResult topResult) {
    return new DiagnosisListResponse(
        diagnosis.getId(),
        diagnosis.getCrop().getName(),
        diagnosis.getImageUrl(),
        topResult != null ? topResult.getDiseaseNameKr() : null,
        topResult != null ? topResult.getConfidence() : null,
        diagnosis.getPrimarySeverity(),
        diagnosis.getTreatmentStatus(),
        diagnosis.getDiagnosedAt(),
        WeatherInfo.from(diagnosis),
        topResult != null ? topResult.getDescription() : null,
        topResult != null ? LesionArea.from(topResult) : null);
  }
}
