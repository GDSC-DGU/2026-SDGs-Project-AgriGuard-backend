package com.gdg.sdg.domain.diagnosis.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gdg.sdg.domain.diagnosis.dto.*;
import com.gdg.sdg.domain.diagnosis.service.DiagnosisService;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.config.WebMvcConfig;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.GlobalExceptionHandler;
import com.gdg.sdg.global.jwt.JwtProvider;
import com.gdg.sdg.global.resolver.CurrentUserIdResolver;
import com.gdg.sdg.global.security.CustomUserDetailsService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DiagnosisController.class)
@Import({CurrentUserIdResolver.class, WebMvcConfig.class, GlobalExceptionHandler.class})
@WithMockUser
class DiagnosisControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private DiagnosisService diagnosisService;
  @MockitoBean private JwtProvider jwtProvider;
  @MockitoBean private CustomUserDetailsService userDetailsService;
  @MockitoBean private UserRepository userRepository;

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID DIAGNOSIS_ID = UUID.randomUUID();

  @BeforeEach
  void setUp() {
    given(userRepository.findByEmail(any()))
        .willReturn(
            Optional.of(
                User.builder()
                    .id(USER_ID)
                    .email("user")
                    .passwordHash("hash")
                    .name("test")
                    .build()));
  }

  @Test
  void getDiagnoses_returns200() throws Exception {
    var item =
        new DiagnosisListResponse(
            DIAGNOSIS_ID,
            "고추",
            "http://img.jpg",
            "탄저병",
            new BigDecimal("92.50"),
            "심각",
            "방제 필요",
            LocalDateTime.of(2026, 5, 15, 19, 30),
            new WeatherInfo(new BigDecimal("22.0"), 78, new BigDecimal("3.0")),
            "탄저병 설명",
            null);
    given(
            diagnosisService.getDiagnoses(
                eq(USER_ID), any(), any(), any(), any(), any(), anyInt(), anyInt()))
        .willReturn(new DiagnosisPageResponse(List.of(item), 0, 20, 1));

    mockMvc
        .perform(get("/diagnoses"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content[0].cropName").value("고추"))
        .andExpect(jsonPath("$.data.totalElements").value(1));
  }

  @Test
  void getDiagnosisDetail_returns200() throws Exception {
    var resultItem =
        new DiagnosisResultResponse(
            UUID.randomUUID(),
            "Anthracnose",
            "탄저병",
            new BigDecimal("92.50"),
            "심각",
            "설명",
            null,
            1,
            List.of(new TreatmentStepResponse(1, "제거", "감염부위 제거", null)),
            "농촌진흥청");
    var detail =
        new DiagnosisDetailResponse(
            DIAGNOSIS_ID,
            "고추",
            "http://img.jpg",
            "경기도 이천시",
            "심각",
            "방제 필요",
            LocalDateTime.of(2026, 5, 15, 19, 30),
            new WeatherInfo(new BigDecimal("22.0"), 78, new BigDecimal("3.0")),
            List.of(resultItem));
    given(diagnosisService.getDiagnosisDetail(USER_ID, DIAGNOSIS_ID)).willReturn(detail);

    mockMvc
        .perform(get("/diagnoses/{id}", DIAGNOSIS_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.cropName").value("고추"))
        .andExpect(jsonPath("$.data.results[0].diseaseName").value("Anthracnose"))
        .andExpect(jsonPath("$.data.results[0].treatmentSteps[0].title").value("제거"));
  }

  @Test
  void getDiagnosisDetail_notFound_returns404() throws Exception {
    given(diagnosisService.getDiagnosisDetail(USER_ID, DIAGNOSIS_ID))
        .willThrow(new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND));

    mockMvc
        .perform(get("/diagnoses/{id}", DIAGNOSIS_ID))
        .andExpect(status().isNotFound());
  }

  @Test
  void updateTreatmentStatus_returns200() throws Exception {
    doNothing().when(diagnosisService).updateTreatmentStatus(USER_ID, DIAGNOSIS_ID, "방제 완료");

    mockMvc
        .perform(
            patch("/diagnoses/{id}/treatment-status", DIAGNOSIS_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"treatmentStatus\":\"방제 완료\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true));
  }

  @Test
  void updateTreatmentStatus_notFound_returns404() throws Exception {
    doThrow(new EntityNotFoundException(ErrorCode.DIAGNOSIS_NOT_FOUND))
        .when(diagnosisService)
        .updateTreatmentStatus(USER_ID, DIAGNOSIS_ID, "방제 완료");

    mockMvc
        .perform(
            patch("/diagnoses/{id}/treatment-status", DIAGNOSIS_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"treatmentStatus\":\"방제 완료\"}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void getSimilarCases_returns200() throws Exception {
    var similar =
        new SimilarCaseResponse(
            UUID.randomUUID(),
            "경기 여주시",
            "고추",
            "심각",
            new WeatherInfo(new BigDecimal("28.0"), 85, new BigDecimal("5.0")),
            LocalDateTime.of(2026, 5, 10, 14, 0));
    given(diagnosisService.getSimilarCases(USER_ID, DIAGNOSIS_ID)).willReturn(List.of(similar));

    mockMvc
        .perform(get("/diagnoses/{id}/similar-cases", DIAGNOSIS_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].cropName").value("고추"))
        .andExpect(jsonPath("$.data[0].location").value("경기 여주시"));
  }

  @Test
  void getMonthlyStats_returns200() throws Exception {
    given(diagnosisService.getMonthlyStats(USER_ID, 2026))
        .willReturn(List.of(new MonthlyStatsResponse(5, 3, 1, 2)));

    mockMvc
        .perform(get("/diagnoses/stats/monthly").param("year", "2026"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].month").value(5))
        .andExpect(jsonPath("$.data[0].totalCount").value(3));
  }
}
