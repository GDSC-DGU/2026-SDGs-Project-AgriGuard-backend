package com.gdg.sdg.domain.calendar.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gdg.sdg.domain.calendar.dto.CalendarDayResponse;
import com.gdg.sdg.domain.calendar.dto.CalendarDiagnosisResponse;
import com.gdg.sdg.domain.calendar.service.CalendarService;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.config.WebMvcConfig;
import com.gdg.sdg.global.exception.GlobalExceptionHandler;
import com.gdg.sdg.global.jwt.JwtProvider;
import com.gdg.sdg.global.resolver.CurrentUserIdResolver;
import com.gdg.sdg.global.security.CustomUserDetailsService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CalendarController.class)
@Import({CurrentUserIdResolver.class, WebMvcConfig.class, GlobalExceptionHandler.class})
@WithMockUser
class CalendarControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private CalendarService calendarService;
  @MockitoBean private JwtProvider jwtProvider;
  @MockitoBean private CustomUserDetailsService userDetailsService;
  @MockitoBean private UserRepository userRepository;

  private static final UUID USER_ID = UUID.randomUUID();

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
  void getMonthlyCalendar_returns200() throws Exception {
    given(calendarService.getMonthlyCalendar(USER_ID, 2026, 5))
        .willReturn(List.of(new CalendarDayResponse(LocalDate.of(2026, 5, 15), 2, 0, 1, 1, 1)));

    mockMvc
        .perform(get("/calendar/diagnoses").param("year", "2026").param("month", "5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].date").value("2026-05-15"))
        .andExpect(jsonPath("$.data[0].count").value(2))
        .andExpect(jsonPath("$.data[0].severeCount").value(1));
  }

  @Test
  void getDiagnosesByDate_returns200() throws Exception {
    given(calendarService.getDiagnosesByDate(USER_ID, LocalDate.of(2026, 5, 15)))
        .willReturn(
            List.of(
                new CalendarDiagnosisResponse(
                    UUID.randomUUID(),
                    "고추",
                    "탄저병",
                    "심각",
                    "http://img.jpg",
                    new BigDecimal("92.50"),
                    "경기도 이천시")));

    mockMvc
        .perform(get("/calendar/diagnoses/{date}", "2026-05-15"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].cropName").value("고추"))
        .andExpect(jsonPath("$.data[0].diseaseName").value("탄저병"));
  }

  @Test
  @WithAnonymousUser
  void getMonthlyCalendar_noHeader_returns401() throws Exception {
    mockMvc
        .perform(get("/calendar/diagnoses").param("year", "2026").param("month", "5"))
        .andExpect(status().isUnauthorized());
  }
}
