package com.gdg.sdg.domain.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;

public record TreatmentStatusUpdateRequest(
    @NotBlank(message = "방제 상태를 입력해주세요.") String treatmentStatus) {}
