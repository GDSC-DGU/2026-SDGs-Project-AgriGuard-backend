package com.gdg.sdg.domain.user.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gdg.sdg.domain.user.dto.NotificationSettingsResponse;
import com.gdg.sdg.domain.user.dto.UserResponse;
import com.gdg.sdg.domain.user.dto.UserSummaryResponse;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.domain.user.service.UserService;
import com.gdg.sdg.global.config.WebMvcConfig;
import com.gdg.sdg.global.exception.EntityNotFoundException;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.GlobalExceptionHandler;
import com.gdg.sdg.global.exception.InvalidPasswordException;
import com.gdg.sdg.global.jwt.JwtProvider;
import com.gdg.sdg.global.resolver.CurrentUserIdResolver;
import com.gdg.sdg.global.security.CustomUserDetailsService;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import({CurrentUserIdResolver.class, WebMvcConfig.class, GlobalExceptionHandler.class})
@WithMockUser
class UserControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private UserService userService;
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
  void getMyPage_returns200() throws Exception {
    given(userService.getMyPage(USER_ID))
        .willReturn(
            new UserResponse(
                USER_ID,
                "김농부",
                "test@example.com",
                "010-1234-5678",
                "경기도 이천시",
                "노지 재배",
                LocalDate.of(2025, 3, 15)));

    mockMvc
        .perform(get("/users/mypage"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value("김농부"))
        .andExpect(jsonPath("$.data.email").value("test@example.com"));
  }

  @Test
  @WithAnonymousUser
  void getMyPage_noHeader_returns401() throws Exception {
    mockMvc.perform(get("/users/mypage")).andExpect(status().isUnauthorized());
  }

  @Test
  void updateMyPage_returns200() throws Exception {
    doNothing().when(userService).updateMyPage(eq(USER_ID), any());

    mockMvc
        .perform(
            patch("/users/mypage")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"새이름\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true));
  }

  @Test
  void changePassword_returns200() throws Exception {
    doNothing().when(userService).changePassword(eq(USER_ID), any());

    mockMvc
        .perform(
            patch("/users/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"old\",\"newPassword\":\"new\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true));
  }

  @Test
  void changePassword_wrongPassword_returns400() throws Exception {
    doThrow(new InvalidPasswordException()).when(userService).changePassword(eq(USER_ID), any());

    mockMvc
        .perform(
            patch("/users/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"wrong\",\"newPassword\":\"new\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deleteUser_returns200() throws Exception {
    doNothing().when(userService).deleteUser(eq(USER_ID), any());

    mockMvc
        .perform(
            delete("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"password\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true));
  }

  @Test
  void getSummary_returns200() throws Exception {
    given(userService.getSummary(USER_ID)).willReturn(new UserSummaryResponse(24, 5, 19));

    mockMvc
        .perform(get("/users/mypage/summary"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalDiagnosisCount").value(24))
        .andExpect(jsonPath("$.data.monthlyDiagnosisCount").value(5))
        .andExpect(jsonPath("$.data.treatmentCompletedCount").value(19));
  }

  @Test
  void getNotificationSettings_returns200() throws Exception {
    given(userService.getNotificationSettings(USER_ID))
        .willReturn(new NotificationSettingsResponse(true, true, false));

    mockMvc
        .perform(get("/users/notification-settings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.diagnosisResult").value(true))
        .andExpect(jsonPath("$.data.weatherAlert").value(false));
  }

  @Test
  void updateNotificationSettings_returns200() throws Exception {
    doNothing().when(userService).updateNotificationSettings(eq(USER_ID), any());

    mockMvc
        .perform(
            patch("/users/notification-settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"weatherAlert\":true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true));
  }

  @Test
  void getMyPage_userNotFound_returns404() throws Exception {
    given(userService.getMyPage(USER_ID))
        .willThrow(new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

    mockMvc
        .perform(get("/users/mypage"))
        .andExpect(status().isNotFound());
  }
}
