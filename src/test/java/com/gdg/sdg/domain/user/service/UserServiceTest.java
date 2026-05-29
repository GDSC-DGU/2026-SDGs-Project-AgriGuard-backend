package com.gdg.sdg.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.user.dto.*;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.InvalidPasswordException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private DiagnosisRepository diagnosisRepository;
  @Mock private PasswordEncoder passwordEncoder;
  @InjectMocks private UserService userService;

  private UUID userId;
  private User user;

  @BeforeEach
  void setUp() {
    userId = UUID.randomUUID();
    user =
        User.builder()
            .id(userId)
            .email("test@example.com")
            .name("김농부")
            .passwordHash("hashedPassword")
            .phone("010-1234-5678")
            .location("경기도 이천시")
            .farmType("노지 재배")
            .notifyDiagnosisResult(true)
            .notifyTreatmentReminder(true)
            .notifyWeatherAlert(false)
            .createdAt(LocalDateTime.of(2025, 3, 15, 0, 0))
            .build();
  }

  @Nested
  class GetMyPage {

    @Test
    void success() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));

      UserResponse result = userService.getMyPage(userId);

      assertThat(result.id()).isEqualTo(userId);
      assertThat(result.name()).isEqualTo("김농부");
      assertThat(result.email()).isEqualTo("test@example.com");
      assertThat(result.joinedAt()).isEqualTo("2025-03-15");
    }

    @Test
    void userNotFound_throwsException() {
      given(userRepository.findById(userId)).willReturn(Optional.empty());

      assertThatThrownBy(() -> userService.getMyPage(userId))
          .isInstanceOf(EntityNotFoundException.class);
    }
  }

  @Nested
  class UpdateMyPage {

    @Test
    void updatesOnlyProvidedFields() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));

      userService.updateMyPage(userId, new UserUpdateRequest("새이름", null, null, null));

      assertThat(user.getName()).isEqualTo("새이름");
      assertThat(user.getPhone()).isEqualTo("010-1234-5678");
    }

    @Test
    void updatesAllFields() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));

      userService.updateMyPage(
          userId, new UserUpdateRequest("새이름", "010-9999-9999", "서울시", "시설 재배"));

      assertThat(user.getName()).isEqualTo("새이름");
      assertThat(user.getPhone()).isEqualTo("010-9999-9999");
      assertThat(user.getLocation()).isEqualTo("서울시");
      assertThat(user.getFarmType()).isEqualTo("시설 재배");
    }
  }

  @Nested
  class ChangePassword {

    @Test
    void success() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(passwordEncoder.matches("currentPw", "hashedPassword")).willReturn(true);
      given(passwordEncoder.encode("newPw")).willReturn("newHashedPw");

      userService.changePassword(userId, new PasswordChangeRequest("currentPw", "newPw"));

      assertThat(user.getPasswordHash()).isEqualTo("newHashedPw");
    }

    @Test
    void wrongCurrentPassword_throwsException() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(passwordEncoder.matches("wrongPw", "hashedPassword")).willReturn(false);

      assertThatThrownBy(
              () ->
                  userService.changePassword(userId, new PasswordChangeRequest("wrongPw", "newPw")))
          .isInstanceOf(InvalidPasswordException.class);
    }
  }

  @Nested
  class DeleteUser {

    @Test
    void success() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(passwordEncoder.matches("password", "hashedPassword")).willReturn(true);

      userService.deleteUser(userId, new UserDeleteRequest("password"));

      verify(userRepository).delete(user);
    }

    @Test
    void wrongPassword_throwsException() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(passwordEncoder.matches("wrong", "hashedPassword")).willReturn(false);

      assertThatThrownBy(() -> userService.deleteUser(userId, new UserDeleteRequest("wrong")))
          .isInstanceOf(InvalidPasswordException.class);
    }
  }

  @Nested
  class GetSummary {

    @Test
    void returnsCounts() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));
      given(diagnosisRepository.countByUserId(userId)).willReturn(24L);
      given(diagnosisRepository.countByUserIdAndDiagnosedAtAfter(any(), any())).willReturn(5L);
      given(diagnosisRepository.countByUserIdAndTreatmentStatus(userId, "방제 완료")).willReturn(19L);

      UserSummaryResponse result = userService.getSummary(userId);

      assertThat(result.totalDiagnosisCount()).isEqualTo(24);
      assertThat(result.monthlyDiagnosisCount()).isEqualTo(5);
      assertThat(result.treatmentCompletedCount()).isEqualTo(19);
    }
  }

  @Nested
  class NotificationSettings {

    @Test
    void getSettings() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));

      NotificationSettingsResponse result = userService.getNotificationSettings(userId);

      assertThat(result.diagnosisResult()).isTrue();
      assertThat(result.treatmentReminder()).isTrue();
      assertThat(result.weatherAlert()).isFalse();
    }

    @Test
    void updateSettings_partialUpdate() {
      given(userRepository.findById(userId)).willReturn(Optional.of(user));

      userService.updateNotificationSettings(
          userId, new NotificationSettingsUpdateRequest(null, null, true));

      assertThat(user.getNotifyDiagnosisResult()).isTrue();
      assertThat(user.getNotifyWeatherAlert()).isTrue();
    }
  }
}
