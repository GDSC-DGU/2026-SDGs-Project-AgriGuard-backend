package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.treatment.entity.TreatmentStep;

public record TreatmentStepResponse(
    int stepOrder, String title, String description, String chemical) {

  public static TreatmentStepResponse from(TreatmentStep step) {
    return new TreatmentStepResponse(
        step.getStepOrder(), step.getTitle(), step.getDescription(), step.getChemical());
  }
}
