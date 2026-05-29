package com.gdg.sdg.domain.user.dto;

public record NotificationSettingsUpdateRequest(
    Boolean diagnosisResult, Boolean treatmentReminder, Boolean weatherAlert) {}
