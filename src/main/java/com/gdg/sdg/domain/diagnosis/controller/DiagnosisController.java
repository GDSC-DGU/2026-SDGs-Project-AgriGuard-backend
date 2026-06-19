package com.gdg.sdg.domain.diagnosis.controller;

import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

import com.gdg.sdg.domain.diagnosis.dto.*;
import com.gdg.sdg.domain.diagnosis.service.DiagnosisService;
import com.gdg.sdg.global.common.ApiResponse;
import com.gdg.sdg.global.resolver.CurrentUserId;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/diagnoses")
@RequiredArgsConstructor
public class DiagnosisController {

  private final DiagnosisService diagnosisService;

  @PostMapping(consumes = MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ApiResponse<DiagnosisDetailResponse>> createDiagnosis(
      @CurrentUserId UUID userId,
      @Valid @ModelAttribute DiagnosisCreateRequest request,
      @RequestPart("image") MultipartFile file) {
    return ResponseEntity.ok(
        ApiResponse.ok(diagnosisService.createDiagnosis(userId, request, file)));
  }

  @GetMapping
  public ResponseEntity<ApiResponse<DiagnosisPageResponse>> getDiagnoses(
      @CurrentUserId UUID userId,
      @RequestParam(required = false) Integer cropId,
      @RequestParam(required = false) String severity,
      @RequestParam(required = false) String treatmentStatus,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(
        ApiResponse.ok(
            diagnosisService.getDiagnoses(
                userId, cropId, severity, treatmentStatus, startDate, endDate, page, size)));
  }

  @GetMapping("/{diagnosisId}")
  public ResponseEntity<ApiResponse<DiagnosisDetailResponse>> getDiagnosisDetail(
      @CurrentUserId UUID userId, @PathVariable UUID diagnosisId) {
    return ResponseEntity.ok(
        ApiResponse.ok(diagnosisService.getDiagnosisDetail(userId, diagnosisId)));
  }

  @PatchMapping("/{diagnosisId}/treatment-status")
  public ResponseEntity<ApiResponse<Void>> updateTreatmentStatus(
      @CurrentUserId UUID userId,
      @PathVariable UUID diagnosisId,
      @Valid @RequestBody TreatmentStatusUpdateRequest request) {
    diagnosisService.updateTreatmentStatus(userId, diagnosisId, request.treatmentStatus());
    return ResponseEntity.ok(ApiResponse.ok());
  }

  @GetMapping("/{diagnosisId}/similar-cases")
  public ResponseEntity<ApiResponse<List<SimilarCaseResponse>>> getSimilarCases(
      @CurrentUserId UUID userId, @PathVariable UUID diagnosisId) {
    return ResponseEntity.ok(ApiResponse.ok(diagnosisService.getSimilarCases(userId, diagnosisId)));
  }

  @GetMapping("/stats/monthly")
  public ResponseEntity<ApiResponse<List<MonthlyStatsResponse>>> getMonthlyStats(
      @CurrentUserId UUID userId, @RequestParam int year) {
    return ResponseEntity.ok(ApiResponse.ok(diagnosisService.getMonthlyStats(userId, year)));
  }
}
