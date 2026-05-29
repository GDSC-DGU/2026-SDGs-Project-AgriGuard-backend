package com.gdg.sdg.domain.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.integration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class UserRepositoryIntegrationTest extends BaseIntegrationTest {

  @Autowired private UserRepository userRepository;

  @Test
  void save_withNotificationDefaults() {
    User user =
        User.builder().email("test@example.com").passwordHash("hashed").name("테스트 유저").build();

    User saved = userRepository.save(user);
    userRepository.flush();

    User found = userRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getNotifyDiagnosisResult()).isTrue();
    assertThat(found.getNotifyTreatmentReminder()).isTrue();
    assertThat(found.getNotifyWeatherAlert()).isFalse();
  }

  @Test
  void save_withCustomNotificationSettings() {
    User user =
        User.builder()
            .email("custom@example.com")
            .passwordHash("hashed")
            .name("커스텀 유저")
            .notifyDiagnosisResult(false)
            .notifyTreatmentReminder(false)
            .notifyWeatherAlert(true)
            .build();

    User saved = userRepository.save(user);
    userRepository.flush();

    User found = userRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getNotifyDiagnosisResult()).isFalse();
    assertThat(found.getNotifyTreatmentReminder()).isFalse();
    assertThat(found.getNotifyWeatherAlert()).isTrue();
  }
}
