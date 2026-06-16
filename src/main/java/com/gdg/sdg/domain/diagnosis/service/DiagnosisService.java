package com.gdg.sdg.domain.diagnosis.service;

import com.gdg.sdg.domain.diagnosis.dto.*;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import com.gdg.sdg.domain.treatment.repository.TreatmentStepRepository;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.ErrorCode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiagnosisService {

  private final DiagnosisRepository diagnosisRepository;
  private final DiagnosisResultRepository diagnosisResultRepository;
  private final TreatmentStepRepository treatmentStepRepository;

  public DiagnosisPageResponse getDiagnoses(
      UUID userId,
      Integer cropId,
      String severity,
      String treatmentStatus,
      LocalDate startDate,
      LocalDate endDate,
      int page,
      int size) {
    LocalDateTime startDateTime =
        startDate != null ? startDate.atStartOfDay() : LocalDateTime.of(2000, 1, 1, 0, 0);
    LocalDateTime endDateTime =
        endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.of(9999, 12, 31, 23, 59);

    Page<Diagnosis> diagnosisPage =
        diagnosisRepository.findByFilters(
            userId,
            cropId,
            severity,
            treatmentStatus,
            startDateTime,
            endDateTime,
            PageRequest.of(page, size));

    List<UUID> diagnosisIds = diagnosisPage.getContent().stream().map(Diagnosis::getId).toList();

    Map<UUID, DiagnosisResult> topResultMap = getTopResultMap(diagnosisIds);

    List<DiagnosisListResponse> content =
        diagnosisPage.getContent().stream()
            .map(d -> DiagnosisListResponse.from(d, topResultMap.get(d.getId())))
            .toList();

    return new DiagnosisPageResponse(
        content,
        diagnosisPage.getNumber(),
        diagnosisPage.getSize(),
        diagnosisPage.getTotalElements());
  }

  public DiagnosisDetailResponse getDiagnosisDetail(UUID userId, UUID diagnosisId) {
    Diagnosis diagnosis =
        diagnosisRepository
            .findByIdAndUserIdWithCrop(diagnosisId, userId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND));

    List<DiagnosisResult> results =
        diagnosisResultRepository.findByDiagnosisIdOrderByRankAsc(diagnosisId);

    List<DiagnosisResultResponse> resultResponses =
        results.stream()
            .map(
                r -> {
                  List<TreatmentStepResponse> steps =
                      treatmentStepRepository
                          .findByDiseaseNameOrderByStepOrderAsc(r.getDiseaseName())
                          .stream()
                          .map(TreatmentStepResponse::from)
                          .toList();
                  return DiagnosisResultResponse.from(r, steps);
                })
            .toList();

    return DiagnosisDetailResponse.from(diagnosis, resultResponses);
  }

  @Transactional
  public void updateTreatmentStatus(UUID userId, UUID diagnosisId, String treatmentStatus) {
    int updated = diagnosisRepository.updateTreatmentStatus(diagnosisId, userId, treatmentStatus);
    if (updated == 0) {
      throw new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND);
    }
  }

  public List<SimilarCaseResponse> getSimilarCases(UUID userId, UUID diagnosisId) {
    Diagnosis diagnosis =
        diagnosisRepository
            .findByIdAndUserId(diagnosisId, userId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND));

    DiagnosisResult topResult =
        diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosisId).orElse(null);

    if (topResult == null) {
      return List.of();
    }

    List<Diagnosis> similarCases =
        diagnosisRepository.findSimilarCases(
            userId, topResult.getDiseaseName(), PageRequest.of(0, 10));

    return similarCases.stream().map(SimilarCaseResponse::from).toList();
  }

  public List<MonthlyStatsResponse> getMonthlyStats(UUID userId, int year) {
    List<Object[]> rows = diagnosisRepository.findMonthlyStats(userId, year);
    return rows.stream()
        .map(
            row ->
                new MonthlyStatsResponse(
                    ((Number) row[0]).intValue(),
                    ((Number) row[1]).longValue(),
                    ((Number) row[2]).longValue(),
                    ((Number) row[3]).longValue()))
        .toList();
  }

  private Map<UUID, DiagnosisResult> getTopResultMap(List<UUID> diagnosisIds) {
    return diagnosisIds.stream()
        .collect(
            Collectors.toMap(
                id -> id,
                id ->
                    diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(id).orElse(null),
                (a, b) -> a));
  }
}
