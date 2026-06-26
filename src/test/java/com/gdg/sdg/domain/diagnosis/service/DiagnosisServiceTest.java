package com.gdg.sdg.domain.diagnosis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.diagnosis.dto.*;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import com.gdg.sdg.domain.treatment.entity.TreatmentStep;
import com.gdg.sdg.domain.treatment.repository.TreatmentStepRepository;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class DiagnosisServiceTest {

  @Mock private DiagnosisRepository diagnosisRepository;
  @Mock private DiagnosisResultRepository diagnosisResultRepository;
  @Mock private TreatmentStepRepository treatmentStepRepository;
  @InjectMocks private DiagnosisService diagnosisService;

  private UUID userId;
  private UUID diagnosisId;
  private Crop crop;
  private User user;
  private Diagnosis diagnosis;
  private DiagnosisResult diagnosisResult;

  @BeforeEach
  void setUp() {
    userId = UUID.randomUUID();
    diagnosisId = UUID.randomUUID();
    crop = Crop.builder().id(1).name("고추").build();
    user = User.builder().id(userId).name("김농부").build();
    diagnosis =
        Diagnosis.builder()
            .id(diagnosisId)
            .user(user)
            .crop(crop)
            .imageUrl("http://image.jpg")
            .location("경기도 이천시")
            .primarySeverity("심각")
            .treatmentStatus("방제 필요")
            .temperature(new BigDecimal("22.0"))
            .humidity(78)
            .precipitation(new BigDecimal("3.0"))
            .diagnosedAt(LocalDateTime.of(2026, 5, 15, 19, 30))
            .build();
    diagnosisResult =
        DiagnosisResult.builder()
            .id(UUID.randomUUID())
            .diagnosis(diagnosis)
            .diseaseName("Anthracnose")
            .diseaseNameKr("탄저병")
            .confidence(new BigDecimal("92.50"))
            .severity("심각")
            .rank(1)
            .description("잎과 열매에 갈색 반점")
            .source("농촌진흥청")
            .build();
  }

  @Nested
  class GetDiagnoses {

    @Test
    void returnsPagedResults() {
      var page = new PageImpl<>(List.of(diagnosis), PageRequest.of(0, 20), 1);
      given(diagnosisRepository.findByFilters(eq(userId), any(), any(), any(), any(), any(), any()))
          .willReturn(page);
      given(diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosisId))
          .willReturn(Optional.of(diagnosisResult));

      DiagnosisPageResponse result =
          diagnosisService.getDiagnoses(userId, null, null, null, null, null, 0, 20);

      assertThat(result.totalElements()).isEqualTo(1);
      assertThat(result.content()).hasSize(1);
      assertThat(result.content().get(0).cropName()).isEqualTo("고추");
      assertThat(result.content().get(0).diseaseName()).isEqualTo("탄저병");
      assertThat(result.content().get(0).weather().temperature())
          .isEqualByComparingTo(new BigDecimal("22.0"));
    }

    @Test
    void emptyPage() {
      var page = new PageImpl<Diagnosis>(List.of(), PageRequest.of(0, 20), 0);
      given(diagnosisRepository.findByFilters(eq(userId), any(), any(), any(), any(), any(), any()))
          .willReturn(page);

      DiagnosisPageResponse result =
          diagnosisService.getDiagnoses(userId, null, null, null, null, null, 0, 20);

      assertThat(result.content()).isEmpty();
      assertThat(result.totalElements()).isZero();
    }
  }

  @Nested
  class GetDiagnosisDetail {

    @Test
    void returnsDetailWithResultsAndTreatmentSteps() {
      given(diagnosisRepository.findByIdAndUserIdWithCrop(diagnosisId, userId))
          .willReturn(Optional.of(diagnosis));
      given(diagnosisResultRepository.findByDiagnosisIdOrderByRankAsc(diagnosisId))
          .willReturn(List.of(diagnosisResult));
      TreatmentStep step =
          TreatmentStep.builder().stepOrder(1).title("감염 부위 제거").description("제거 후 소각").build();
      given(treatmentStepRepository.findByDiseaseNameOrderByStepOrderAsc("Anthracnose"))
          .willReturn(List.of(step));

      DiagnosisDetailResponse result = diagnosisService.getDiagnosisDetail(userId, diagnosisId);

      assertThat(result.cropName()).isEqualTo("고추");
      assertThat(result.location()).isEqualTo("경기도 이천시");
      assertThat(result.results()).hasSize(1);
      assertThat(result.results().get(0).diseaseName()).isEqualTo("Anthracnose");
      assertThat(result.results().get(0).treatmentSteps()).hasSize(1);
      assertThat(result.results().get(0).treatmentSteps().get(0).title()).isEqualTo("감염 부위 제거");
    }

    @Test
    void notFound_throwsException() {
      given(diagnosisRepository.findByIdAndUserIdWithCrop(diagnosisId, userId))
          .willReturn(Optional.empty());

      assertThatThrownBy(() -> diagnosisService.getDiagnosisDetail(userId, diagnosisId))
          .isInstanceOf(EntityNotFoundException.class);
    }
  }

  @Nested
  class UpdateTreatmentStatus {

    @Test
    void success() {
      given(diagnosisRepository.updateTreatmentStatus(diagnosisId, userId, "방제 완료")).willReturn(1);

      diagnosisService.updateTreatmentStatus(userId, diagnosisId, "방제 완료");
    }

    @Test
    void notFound_throwsException() {
      given(diagnosisRepository.updateTreatmentStatus(diagnosisId, userId, "방제 완료")).willReturn(0);

      assertThatThrownBy(() -> diagnosisService.updateTreatmentStatus(userId, diagnosisId, "방제 완료"))
          .isInstanceOf(EntityNotFoundException.class);
    }
  }

  @Nested
  class GetSimilarCases {

    @Test
    void returnsSimilarCases() {
      Diagnosis other =
          Diagnosis.builder()
              .id(UUID.randomUUID())
              .crop(crop)
              .location("경기 여주시")
              .primarySeverity("심각")
              .temperature(new BigDecimal("28.0"))
              .humidity(85)
              .precipitation(new BigDecimal("5.0"))
              .diagnosedAt(LocalDateTime.of(2026, 5, 10, 14, 0))
              .build();
      given(diagnosisRepository.findByIdAndUserIdWithCrop(diagnosisId, userId))
          .willReturn(Optional.of(diagnosis));
      given(diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosisId))
          .willReturn(Optional.of(diagnosisResult));
      given(
              diagnosisRepository.findSimilarCases(
                  eq(userId), eq(crop.getId()), eq("Anthracnose"), any()))
          .willReturn(List.of(other));

      List<SimilarCaseResponse> result = diagnosisService.getSimilarCases(userId, diagnosisId);

      assertThat(result).hasSize(1);
      assertThat(result.get(0).cropName()).isEqualTo("고추");
      assertThat(result.get(0).location()).isEqualTo("경기 여주시");
    }

    @Test
    void noTopResult_returnsEmpty() {
      given(diagnosisRepository.findByIdAndUserIdWithCrop(diagnosisId, userId))
          .willReturn(Optional.of(diagnosis));
      given(diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosisId))
          .willReturn(Optional.empty());

      List<SimilarCaseResponse> result = diagnosisService.getSimilarCases(userId, diagnosisId);

      assertThat(result).isEmpty();
    }
  }

  @Nested
  class GetMonthlyStats {

    @Test
    void returnsStats() {
      given(diagnosisRepository.findMonthlyStats(userId, 2026))
          .willReturn(List.<Object[]>of(new Object[] {5, 3L, 1L, 2L}));

      List<MonthlyStatsResponse> result = diagnosisService.getMonthlyStats(userId, 2026);

      assertThat(result).hasSize(1);
      assertThat(result.get(0).month()).isEqualTo(5);
      assertThat(result.get(0).totalCount()).isEqualTo(3);
      assertThat(result.get(0).severeCount()).isEqualTo(1);
      assertThat(result.get(0).treatmentCompletedCount()).isEqualTo(2);
    }
  }
}
