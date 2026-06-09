package com.gdg.sdg.domain.user.dto;

import java.util.UUID;

public record SignUpResponse(UUID id, String email, String name) {}
