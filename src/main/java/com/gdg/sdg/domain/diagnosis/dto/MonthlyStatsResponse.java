package com.gdg.sdg.domain.diagnosis.dto;

public record MonthlyStatsResponse(
    int month, long totalCount, long severeCount, long treatmentCompletedCount) {}
