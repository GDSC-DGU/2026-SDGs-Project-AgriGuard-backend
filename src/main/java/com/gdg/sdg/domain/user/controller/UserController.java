package com.gdg.sdg.domain.user.controller;

import com.gdg.sdg.domain.user.dto.*;
import com.gdg.sdg.domain.user.service.UserService;
import com.gdg.sdg.global.common.ApiResponse;
import com.gdg.sdg.global.resolver.CurrentUserId;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @GetMapping("/mypage")
  public ResponseEntity<ApiResponse<UserResponse>> getMyPage(@CurrentUserId UUID userId) {
    return ResponseEntity.ok(ApiResponse.ok(userService.getMyPage(userId)));
  }

  @PatchMapping("/mypage")
  public ResponseEntity<ApiResponse<Void>> updateMyPage(
      @CurrentUserId UUID userId, @RequestBody UserUpdateRequest request) {
    userService.updateMyPage(userId, request);
    return ResponseEntity.ok(ApiResponse.ok());
  }

  @PatchMapping("/password")
  public ResponseEntity<ApiResponse<Void>> changePassword(
      @CurrentUserId UUID userId, @Valid @RequestBody PasswordChangeRequest request) {
    userService.changePassword(userId, request);
    return ResponseEntity.ok(ApiResponse.ok());
  }

  @DeleteMapping
  public ResponseEntity<ApiResponse<Void>> deleteUser(
      @CurrentUserId UUID userId, @Valid @RequestBody UserDeleteRequest request) {
    userService.deleteUser(userId, request);
    return ResponseEntity.ok(ApiResponse.ok());
  }

  @GetMapping("/mypage/summary")
  public ResponseEntity<ApiResponse<UserSummaryResponse>> getSummary(@CurrentUserId UUID userId) {
    return ResponseEntity.ok(ApiResponse.ok(userService.getSummary(userId)));
  }

  @GetMapping("/notification-settings")
  public ResponseEntity<ApiResponse<NotificationSettingsResponse>> getNotificationSettings(
      @CurrentUserId UUID userId) {
    return ResponseEntity.ok(ApiResponse.ok(userService.getNotificationSettings(userId)));
  }

  @PatchMapping("/notification-settings")
  public ResponseEntity<ApiResponse<Void>> updateNotificationSettings(
      @CurrentUserId UUID userId, @RequestBody NotificationSettingsUpdateRequest request) {
    userService.updateNotificationSettings(userId, request);
    return ResponseEntity.ok(ApiResponse.ok());
  }
}
