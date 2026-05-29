package com.gdg.sdg.domain.diagnosis;

import static org.assertj.core.api.Assertions.assertThat;

import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.crop.repository.CropRepository;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.integration.BaseIntegrationTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class DiagnosisRepositoryIntegrationTest extends BaseIntegrationTest {

  @Autowired private DiagnosisRepository diagnosisRepository;
  @Autowired private DiagnosisResultRepository diagnosisResultRepository;
  @Autowired private CropRepository cropRepository;
  @Autowired private UserRepository userRepository;

  @Test
  void save_withCropFkAndWeatherSnapshot() {
    User user = createUser("diag@example.com");
    Crop crop = cropRepository.findByName("고추").orElseThrow();

    Diagnosis diagnosis =
        Diagnosis.builder()
            .user(user)
            .crop(crop)
            .imageUrl("https://example.com/image.jpg")
            .primarySeverity("심각")
            .temperature(new BigDecimal("28.5"))
            .humidity(75)
            .precipitation(new BigDecimal("12.3"))
            .build();

    Diagnosis saved = diagnosisRepository.save(diagnosis);
    diagnosisRepository.flush();

    Diagnosis found = diagnosisRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getCrop().getId()).isEqualTo(crop.getId());
    assertThat(found.getTemperature()).isEqualByComparingTo(new BigDecimal("28.5"));
    assertThat(found.getHumidity()).isEqualTo(75);
    assertThat(found.getPrecipitation()).isEqualByComparingTo(new BigDecimal("12.3"));
  }

  @Test
  void save_withNullWeatherFields() {
    User user = createUser("diag-null@example.com");
    Crop crop = cropRepository.findByName("딸기").orElseThrow();

    Diagnosis diagnosis =
        Diagnosis.builder()
            .user(user)
            .crop(crop)
            .imageUrl("https://example.com/image2.jpg")
            .primarySeverity("경미")
            .build();

    Diagnosis saved = diagnosisRepository.save(diagnosis);
    diagnosisRepository.flush();

    Diagnosis found = diagnosisRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getTemperature()).isNull();
    assertThat(found.getHumidity()).isNull();
    assertThat(found.getPrecipitation()).isNull();
  }

  @Test
  void saveResult_withDescriptionAndSource() {
    User user = createUser("result@example.com");
    Crop crop = cropRepository.findByName("토마토").orElseThrow();

    Diagnosis diagnosis =
        Diagnosis.builder()
            .user(user)
            .crop(crop)
            .imageUrl("https://example.com/image3.jpg")
            .primarySeverity("보통")
            .build();
    diagnosisRepository.saveAndFlush(diagnosis);

    DiagnosisResult result =
        DiagnosisResult.builder()
            .diagnosis(diagnosis)
            .diseaseName("late_blight")
            .diseaseNameKr("역병")
            .confidence(new BigDecimal("95.50"))
            .severity("심각")
            .description("잎에 갈색 반점이 나타나며 빠르게 확산됩니다.")
            .source("농촌진흥청 병해충 도감")
            .build();

    DiagnosisResult saved = diagnosisResultRepository.save(result);
    diagnosisResultRepository.flush();

    DiagnosisResult found = diagnosisResultRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getDescription()).isEqualTo("잎에 갈색 반점이 나타나며 빠르게 확산됩니다.");
    assertThat(found.getSource()).isEqualTo("농촌진흥청 병해충 도감");
  }

  @Test
  void saveResult_withNullDescriptionAndSource() {
    User user = createUser("result-null@example.com");
    Crop crop = cropRepository.findByName("오이").orElseThrow();

    Diagnosis diagnosis =
        Diagnosis.builder()
            .user(user)
            .crop(crop)
            .imageUrl("https://example.com/image4.jpg")
            .primarySeverity("경미")
            .build();
    diagnosisRepository.saveAndFlush(diagnosis);

    DiagnosisResult result =
        DiagnosisResult.builder()
            .diagnosis(diagnosis)
            .diseaseName("powdery_mildew")
            .diseaseNameKr("흰가루병")
            .confidence(new BigDecimal("88.00"))
            .severity("보통")
            .build();

    DiagnosisResult saved = diagnosisResultRepository.save(result);
    diagnosisResultRepository.flush();

    DiagnosisResult found = diagnosisResultRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getDescription()).isNull();
    assertThat(found.getSource()).isNull();
  }

  private User createUser(String email) {
    User user = User.builder().email(email).passwordHash("hashed").name("테스트 유저").build();
    return userRepository.saveAndFlush(user);
  }
}
