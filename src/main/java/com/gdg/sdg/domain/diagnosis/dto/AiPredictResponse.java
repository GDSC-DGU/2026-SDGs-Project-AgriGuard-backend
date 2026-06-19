package com.gdg.sdg.domain.diagnosis.dto;

import java.math.BigDecimal;
import java.util.List;

public record AiPredictResponse(
    String cropName,
    String diseaseName,
    String diseaseNameKr,
    BigDecimal confidence,
    String severity,
    String description,
    boolean isHealthy,
    String source,
    boolean lowConfidence,
    List<CandidateResponse> candidates,
    Double inferenceMs) {

  public record CandidateResponse(
      String diseaseName,
      String diseaseNameKr,
      BigDecimal confidence,
      int rank,
      LesionResponse lesion) {}

  public record LesionResponse(BigDecimal x, BigDecimal y, BigDecimal w, BigDecimal h) {}
}
