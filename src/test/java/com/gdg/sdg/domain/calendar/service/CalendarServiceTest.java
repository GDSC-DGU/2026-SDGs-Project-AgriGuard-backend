package com.gdg.sdg.domain.calendar.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import com.gdg.sdg.domain.calendar.dto.CalendarDayResponse;
import com.gdg.sdg.domain.calendar.dto.CalendarDiagnosisResponse;
import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalendarServiceTest {

  @Mock private DiagnosisRepository diagnosisRepository;
  @Mock private DiagnosisResultRepository diagnosisResultRepository;
  @InjectMocks private CalendarService calendarService;

  private UUID userId;
  private Crop crop;
  private Diagnosis diagnosis1;
  private Diagnosis diagnosis2;

  @BeforeEach
  void setUp() {
    userId = UUID.randomUUID();
    crop = Crop.builder().id(1).name("고추").build();
    diagnosis1 =
        Diagnosis.builder()
            .id(UUID.randomUUID())
            .crop(crop)
            .primarySeverity("심각")
            .treatmentStatus("방제 필요")
            .diagnosedAt(LocalDateTime.of(2026, 5, 15, 10, 0))
            .build();
    diagnosis2 =
        Diagnosis.builder()
            .id(UUID.randomUUID())
            .crop(crop)
            .primarySeverity("보통")
            .treatmentStatus("방제 완료")
            .diagnosedAt(LocalDateTime.of(2026, 5, 15, 14, 0))
            .build();
  }

  @Test
  void getMonthlyCalendar_groupsByDate() {
    given(diagnosisRepository.findByUserIdAndDiagnosedAtBetweenWithCrop(eq(userId), any(), any()))
        .willReturn(List.of(diagnosis1, diagnosis2));

    List<CalendarDayResponse> result = calendarService.getMonthlyCalendar(userId, 2026, 5);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).date()).isEqualTo(LocalDate.of(2026, 5, 15));
    assertThat(result.get(0).count()).isEqualTo(2);
    assertThat(result.get(0).severeCount()).isEqualTo(1);
    assertThat(result.get(0).treatmentRequiredCount()).isEqualTo(1);
  }

  @Test
  void getMonthlyCalendar_emptyMonth() {
    given(diagnosisRepository.findByUserIdAndDiagnosedAtBetweenWithCrop(eq(userId), any(), any()))
        .willReturn(List.of());

    List<CalendarDayResponse> result = calendarService.getMonthlyCalendar(userId, 2026, 5);

    assertThat(result).isEmpty();
  }

  @Test
  void getDiagnosesByDate_returnsListWithDiseaseName() {
    DiagnosisResult topResult =
        DiagnosisResult.builder()
            .diseaseNameKr("탄저병")
            .confidence(new BigDecimal("92.50"))
            .rank(1)
            .build();
    given(diagnosisRepository.findByUserIdAndDiagnosedAtBetweenWithCrop(eq(userId), any(), any()))
        .willReturn(List.of(diagnosis1));
    given(diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosis1.getId()))
        .willReturn(Optional.of(topResult));

    List<CalendarDiagnosisResponse> result =
        calendarService.getDiagnosesByDate(userId, LocalDate.of(2026, 5, 15));

    assertThat(result).hasSize(1);
    assertThat(result.get(0).cropName()).isEqualTo("고추");
    assertThat(result.get(0).diseaseName()).isEqualTo("탄저병");
    assertThat(result.get(0).severity()).isEqualTo("심각");
  }

  @Test
  void getDiagnosesByDate_noResult_diseaseNameNull() {
    given(diagnosisRepository.findByUserIdAndDiagnosedAtBetweenWithCrop(eq(userId), any(), any()))
        .willReturn(List.of(diagnosis1));
    given(diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosis1.getId()))
        .willReturn(Optional.empty());

    List<CalendarDiagnosisResponse> result =
        calendarService.getDiagnosesByDate(userId, LocalDate.of(2026, 5, 15));

    assertThat(result).hasSize(1);
    assertThat(result.get(0).diseaseName()).isNull();
  }
}
