package com.gdg.sdg.domain.user.dto;

import com.gdg.sdg.domain.user.entity.User;

public record NotificationSettingsResponse(
    boolean diagnosisResult, boolean treatmentReminder, boolean weatherAlert) {

  public static NotificationSettingsResponse from(User user) {
    return new NotificationSettingsResponse(
        user.getNotifyDiagnosisResult(),
        user.getNotifyTreatmentReminder(),
        user.getNotifyWeatherAlert());
  }
}
