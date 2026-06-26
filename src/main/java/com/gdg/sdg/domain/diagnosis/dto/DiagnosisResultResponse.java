package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DiagnosisResultResponse(
    UUID id,
    String diseaseName,
    String diseaseNameKr,
    BigDecimal confidence,
    String severity,
    String description,
    LesionArea lesionArea,
    int rank,
    List<TreatmentStepResponse> treatmentSteps,
    String source) {

  public static DiagnosisResultResponse from(
      DiagnosisResult result, List<TreatmentStepResponse> treatmentSteps) {
    String displayName =
        "unknown".equals(result.getDiseaseName()) ? "탐지 불가" : result.getDiseaseName();
    return new DiagnosisResultResponse(
        result.getId(),
        displayName,
        result.getDiseaseNameKr(),
        result.getConfidence(),
        result.getSeverity(),
        result.getDescription(),
        LesionArea.from(result),
        result.getRank(),
        treatmentSteps,
        result.getSource());
  }
}
