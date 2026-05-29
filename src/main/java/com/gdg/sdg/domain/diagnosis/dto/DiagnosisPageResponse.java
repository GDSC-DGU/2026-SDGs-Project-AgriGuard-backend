package com.gdg.sdg.domain.diagnosis.dto;

import java.util.List;

public record DiagnosisPageResponse(
    List<DiagnosisListResponse> content, int page, int size, long totalElements) {}
