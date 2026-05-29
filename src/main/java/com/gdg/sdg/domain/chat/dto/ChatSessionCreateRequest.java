package com.gdg.sdg.domain.chat.dto;

import java.util.UUID;

public record ChatSessionCreateRequest(UUID diagnosisId, String type) {}
