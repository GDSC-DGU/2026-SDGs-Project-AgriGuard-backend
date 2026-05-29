package com.gdg.sdg.domain.user.dto;

public record UserSummaryResponse(
    long totalDiagnosisCount, long monthlyDiagnosisCount, long treatmentCompletedCount) {}
