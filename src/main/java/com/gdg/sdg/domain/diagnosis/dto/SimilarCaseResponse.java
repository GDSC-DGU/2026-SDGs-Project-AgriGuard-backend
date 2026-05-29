package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import java.time.LocalDateTime;
import java.util.UUID;

public record SimilarCaseResponse(
    UUID id,
    String location,
    String cropName,
    String severity,
    WeatherInfo weather,
    LocalDateTime diagnosedAt) {

  public static SimilarCaseResponse from(Diagnosis diagnosis) {
    return new SimilarCaseResponse(
        diagnosis.getId(),
        diagnosis.getLocation(),
        diagnosis.getCrop().getName(),
        diagnosis.getPrimarySeverity(),
        WeatherInfo.from(diagnosis),
        diagnosis.getDiagnosedAt());
  }
}
