package com.gdg.sdg.domain.calendar.service;

import com.gdg.sdg.domain.calendar.dto.CalendarDayResponse;
import com.gdg.sdg.domain.calendar.dto.CalendarDiagnosisResponse;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarService {

  private final DiagnosisRepository diagnosisRepository;
  private final DiagnosisResultRepository diagnosisResultRepository;

  public List<CalendarDayResponse> getMonthlyCalendar(UUID userId, int year, int month) {
    YearMonth yearMonth = YearMonth.of(year, month);
    LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
    LocalDateTime end = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

    List<Diagnosis> diagnoses =
        diagnosisRepository.findByUserIdAndDiagnosedAtBetweenWithCrop(userId, start, end);

    Map<LocalDate, List<Diagnosis>> grouped =
        diagnoses.stream().collect(Collectors.groupingBy(d -> d.getDiagnosedAt().toLocalDate()));

    return grouped.entrySet().stream()
        .sorted(Map.Entry.comparingByKey())
        .map(
            entry -> {
              LocalDate date = entry.getKey();
              List<Diagnosis> dayDiagnoses = entry.getValue();
              long count = dayDiagnoses.size();
              long mildCount =
                  dayDiagnoses.stream().filter(d -> "경미".equals(d.getPrimarySeverity())).count();
              long moderateCount =
                  dayDiagnoses.stream().filter(d -> "보통".equals(d.getPrimarySeverity())).count();
              long severeCount =
                  dayDiagnoses.stream().filter(d -> "심각".equals(d.getPrimarySeverity())).count();
              long treatmentRequiredCount =
                  dayDiagnoses.stream().filter(d -> "방제 필요".equals(d.getTreatmentStatus())).count();
              return new CalendarDayResponse(
                  date, count, mildCount, moderateCount, severeCount, treatmentRequiredCount);
            })
        .toList();
  }

  public List<CalendarDiagnosisResponse> getDiagnosesByDate(UUID userId, LocalDate date) {
    LocalDateTime start = date.atStartOfDay();
    LocalDateTime end = date.atTime(LocalTime.MAX);

    List<Diagnosis> diagnoses =
        diagnosisRepository.findByUserIdAndDiagnosedAtBetweenWithCrop(userId, start, end);

    return diagnoses.stream()
        .map(
            d -> {
              DiagnosisResult topResult =
                  diagnosisResultRepository
                      .findFirstByDiagnosisIdOrderByRankAsc(d.getId())
                      .orElse(null);
              return CalendarDiagnosisResponse.from(d, topResult);
            })
        .toList();
  }
}
