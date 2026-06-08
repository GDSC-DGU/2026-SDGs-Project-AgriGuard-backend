package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record DiagnosisDetailResponse(
    UUID id,
    String cropName,
    String imageUrl,
    String location,
    String severity,
    String treatmentStatus,
    LocalDateTime diagnosedAt,
    WeatherInfo weather,
    List<DiagnosisResultResponse> results) {

  public static DiagnosisDetailResponse from(
      Diagnosis diagnosis, List<DiagnosisResultResponse> results) {
    return new DiagnosisDetailResponse(
        diagnosis.getId(),
        diagnosis.getCrop().getName(),
        diagnosis.getImageUrl(),
        diagnosis.getLocation(),
        diagnosis.getPrimarySeverity(),
        diagnosis.getTreatmentStatus(),
        diagnosis.getDiagnosedAt(),
        WeatherInfo.from(diagnosis),
        results);
  }
}
