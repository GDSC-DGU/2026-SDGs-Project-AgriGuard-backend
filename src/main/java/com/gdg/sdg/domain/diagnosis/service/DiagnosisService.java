package com.gdg.sdg.domain.diagnosis.service;

import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.crop.repository.CropRepository;
import com.gdg.sdg.domain.diagnosis.client.AiDiagnosisClient;
import com.gdg.sdg.domain.diagnosis.dto.*;
import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisRepository;
import com.gdg.sdg.domain.diagnosis.repository.DiagnosisResultRepository;
import com.gdg.sdg.domain.diagnosis.service.WeatherService.WeatherData;
import com.gdg.sdg.domain.image.service.GcsStorageService;
import com.gdg.sdg.domain.treatment.repository.TreatmentStepRepository;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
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
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiagnosisService {

  private static final Map<String, String> DISEASE_KR_TO_EN =
      Map.ofEntries(
          Map.entry("고추탄저병", "pepper_anthracnose"),
          Map.entry("고추흰가루병", "pepper_powdery_mildew"),
          Map.entry("무검은무늬병", "radish_black_spot"),
          Map.entry("배추검음썩음병", "napa_cabbage_black_rot"),
          Map.entry("배추노균병", "napa_cabbage_downy_mildew"),
          Map.entry("애호박노균병", "zucchini_downy_mildew"),
          Map.entry("애호박흰가루병", "zucchini_powdery_mildew"),
          Map.entry("양배추균핵병", "cabbage_sclerotinia_rot"),
          Map.entry("양배추무름병", "cabbage_soft_rot"),
          Map.entry("오이노균병", "cucumber_downy_mildew"),
          Map.entry("오이흰가루병", "cucumber_powdery_mildew"),
          Map.entry("콩불마름병", "soybean_bacterial_blight"),
          Map.entry("콩점무늬병", "soybean_leaf_spot"),
          Map.entry("토마토잎마름병", "tomato_leaf_blight"),
          Map.entry("파검은무늬병", "green_onion_black_spot"),
          Map.entry("파노균병", "green_onion_downy_mildew"),
          Map.entry("파녹병", "green_onion_rust"),
          Map.entry("호박노균병", "pumpkin_downy_mildew"),
          Map.entry("호박흰가루병", "pumpkin_powdery_mildew"));

  private final DiagnosisRepository diagnosisRepository;
  private final DiagnosisResultRepository diagnosisResultRepository;
  private final TreatmentStepRepository treatmentStepRepository;
  private final CropRepository cropRepository;
  private final UserRepository userRepository;
  private final AiDiagnosisClient aiDiagnosisClient;
  private final GcsStorageService gcsStorageService;
  private final WeatherService weatherService;

  @Transactional
  public DiagnosisDetailResponse createDiagnosis(
      UUID userId, DiagnosisCreateRequest request, MultipartFile file) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

    Crop crop =
        cropRepository
            .findById(request.cropId())
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.CROP_NOT_FOUND));

    AiPredictResponse aiResponse = aiDiagnosisClient.predict(file, crop.getName());

    String imageUrl = gcsStorageService.upload(file);
    String primarySeverity = aiResponse.isHealthy() ? "정상" : aiResponse.severity();

    Diagnosis.DiagnosisBuilder diagnosisBuilder =
        Diagnosis.builder()
            .user(user)
            .crop(crop)
            .imageUrl(imageUrl)
            .location(request.location())
            .primarySeverity(primarySeverity);

    WeatherData weather = weatherService.fetchWeather(request.location());
    if (weather != null) {
      diagnosisBuilder
          .temperature(weather.temperature())
          .humidity(weather.humidity())
          .precipitation(weather.precipitation());
    }

    Diagnosis diagnosis = diagnosisBuilder.build();

    diagnosisRepository.save(diagnosis);

    List<DiagnosisResult> results = buildDiagnosisResults(diagnosis, aiResponse);
    diagnosisResultRepository.saveAll(results);

    List<DiagnosisResultResponse> resultResponses =
        results.stream()
            .map(
                r -> {
                  String treatmentKey = resolveDiseaseName(r);
                  List<TreatmentStepResponse> steps =
                      treatmentStepRepository
                          .findByDiseaseNameOrderByStepOrderAsc(treatmentKey)
                          .stream()
                          .map(TreatmentStepResponse::from)
                          .toList();
                  return DiagnosisResultResponse.from(r, steps);
                })
            .toList();

    return DiagnosisDetailResponse.from(diagnosis, resultResponses);
  }

  private List<DiagnosisResult> buildDiagnosisResults(
      Diagnosis diagnosis, AiPredictResponse aiResponse) {
    if (aiResponse.candidates() == null || aiResponse.candidates().isEmpty()) {
      return List.of(
          DiagnosisResult.builder()
              .diagnosis(diagnosis)
              .diseaseName(aiResponse.diseaseName())
              .diseaseNameKr(aiResponse.diseaseNameKr())
              .confidence(aiResponse.confidence())
              .severity(aiResponse.severity())
              .description(aiResponse.description())
              .source(aiResponse.source())
              .rank(1)
              .build());
    }

    return aiResponse.candidates().stream()
        .map(
            candidate -> {
              DiagnosisResult.DiagnosisResultBuilder builder =
                  DiagnosisResult.builder()
                      .diagnosis(diagnosis)
                      .diseaseName(candidate.diseaseName())
                      .diseaseNameKr(candidate.diseaseNameKr())
                      .confidence(candidate.confidence())
                      .severity(aiResponse.severity())
                      .source(aiResponse.source())
                      .rank(candidate.rank());

              if (candidate.rank() == 1) {
                builder.description(aiResponse.description());
              }

              if (candidate.lesion() != null) {
                builder
                    .lesionX(candidate.lesion().x())
                    .lesionY(candidate.lesion().y())
                    .lesionW(candidate.lesion().w())
                    .lesionH(candidate.lesion().h());
              }

              return builder.build();
            })
        .toList();
  }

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
                  String treatmentKey = resolveDiseaseName(r);
                  List<TreatmentStepResponse> steps =
                      treatmentStepRepository
                          .findByDiseaseNameOrderByStepOrderAsc(treatmentKey)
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
            .findByIdAndUserIdWithCrop(diagnosisId, userId)
            .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND));

    DiagnosisResult topResult =
        diagnosisResultRepository.findFirstByDiagnosisIdOrderByRankAsc(diagnosisId).orElse(null);

    if (topResult == null) {
      return List.of();
    }

    String resolvedName = resolveDiseaseName(topResult);
    List<Diagnosis> similarCases =
        diagnosisRepository.findSimilarCases(
            userId, diagnosis.getCrop().getId(), resolvedName, PageRequest.of(0, 10));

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

  private String resolveDiseaseName(DiagnosisResult result) {
    if ("unknown".equals(result.getDiseaseName())) {
      String mapped = DISEASE_KR_TO_EN.get(result.getDiseaseNameKr());
      return mapped != null ? mapped : result.getDiseaseName();
    }
    return result.getDiseaseName();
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
