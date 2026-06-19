package com.gdg.sdg.domain.diagnosis.dto;

import jakarta.validation.constraints.NotNull;

public record DiagnosisCreateRequest(@NotNull Integer cropId, String location) {}
