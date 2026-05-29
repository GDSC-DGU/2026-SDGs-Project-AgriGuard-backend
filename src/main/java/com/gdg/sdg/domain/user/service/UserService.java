package com.gdg.sdg.domain.user.service;

import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.user.dto.*;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.InvalidPasswordException;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

  private final UserRepository userRepository;
  private final DiagnosisRepository diagnosisRepository;
  private final PasswordEncoder passwordEncoder;

  public UserResponse getMyPage(UUID userId) {
    User user = findUserById(userId);
    return UserResponse.from(user);
  }

  @Transactional
  public void updateMyPage(UUID userId, UserUpdateRequest request) {
    User user = findUserById(userId);
    if (request.name() != null) {
      user.setName(request.name());
    }
    if (request.phone() != null) {
      user.setPhone(request.phone());
    }
    if (request.location() != null) {
      user.setLocation(request.location());
    }
    if (request.farmType() != null) {
      user.setFarmType(request.farmType());
    }
  }

  @Transactional
  public void changePassword(UUID userId, PasswordChangeRequest request) {
    User user = findUserById(userId);
    if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
      throw new InvalidPasswordException();
    }
    user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
  }

  @Transactional
  public void deleteUser(UUID userId, UserDeleteRequest request) {
    User user = findUserById(userId);
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new InvalidPasswordException();
    }
    userRepository.delete(user);
  }

  public UserSummaryResponse getSummary(UUID userId) {
    findUserById(userId);
    long total = diagnosisRepository.countByUserId(userId);
    LocalDateTime firstDayOfMonth =
        LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).toLocalDate().atStartOfDay();
    long monthly = diagnosisRepository.countByUserIdAndDiagnosedAtAfter(userId, firstDayOfMonth);
    long completed = diagnosisRepository.countByUserIdAndTreatmentStatus(userId, "방제 완료");
    return new UserSummaryResponse(total, monthly, completed);
  }

  public NotificationSettingsResponse getNotificationSettings(UUID userId) {
    User user = findUserById(userId);
    return NotificationSettingsResponse.from(user);
  }

  @Transactional
  public void updateNotificationSettings(UUID userId, NotificationSettingsUpdateRequest request) {
    User user = findUserById(userId);
    if (request.diagnosisResult() != null) {
      user.setNotifyDiagnosisResult(request.diagnosisResult());
    }
    if (request.treatmentReminder() != null) {
      user.setNotifyTreatmentReminder(request.treatmentReminder());
    }
    if (request.weatherAlert() != null) {
      user.setNotifyWeatherAlert(request.weatherAlert());
    }
  }

  private User findUserById(UUID userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));
  }
}
