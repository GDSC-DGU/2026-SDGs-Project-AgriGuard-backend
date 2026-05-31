package com.gdg.sdg.domain.auth.controller;

import com.gdg.sdg.domain.auth.dto.LoginRequest;
import com.gdg.sdg.domain.auth.dto.LoginResponse;
import com.gdg.sdg.domain.auth.dto.TokenPair;
import com.gdg.sdg.domain.auth.dto.TokenRefreshResponse;
import com.gdg.sdg.domain.auth.service.AuthService;
import com.gdg.sdg.domain.user.dto.SignUpRequest;
import com.gdg.sdg.domain.user.dto.SignUpResponse;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.ServiceException;
import jakarta.validation.Valid;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private static final String REFRESH_TOKEN_COOKIE = "refresh_token";
  private static final String COOKIE_PATH = "/api/auth";

  private final AuthService authService;

  @Value("${jwt.refresh-token-expiration}")
  private long refreshTokenExpiration;

  @Value("${app.cookie.secure}")
  private boolean cookieSecure;

  @PostMapping("/signup")
  public ResponseEntity<SignUpResponse> signup(@Valid @RequestBody SignUpRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
  }

  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    TokenPair tokenPair = authService.login(request);
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(tokenPair.refreshToken()).toString())
        .body(new LoginResponse(tokenPair.accessToken()));
  }

  @PostMapping("/refresh")
  public ResponseEntity<TokenRefreshResponse> refresh(
      @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false) String refreshToken) {
    if (refreshToken == null) {
      throw new ServiceException(ErrorCode.INVALID_REFRESH_TOKEN);
    }
    TokenPair tokenPair = authService.refresh(refreshToken);
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(tokenPair.refreshToken()).toString())
        .body(new TokenRefreshResponse(tokenPair.accessToken()));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(
      @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false) String refreshToken) {
    if (refreshToken != null) {
      authService.logout(refreshToken);
    }
    return ResponseEntity.noContent()
        .header(HttpHeaders.SET_COOKIE, clearRefreshCookie().toString())
        .build();
  }

  private ResponseCookie buildRefreshCookie(String token) {
    return ResponseCookie.from(REFRESH_TOKEN_COOKIE, token)
        .httpOnly(true)
        .secure(cookieSecure)
        .path(COOKIE_PATH)
        .maxAge(Duration.ofMillis(refreshTokenExpiration))
        .sameSite("Strict")
        .build();
  }

  private ResponseCookie clearRefreshCookie() {
    return ResponseCookie.from(REFRESH_TOKEN_COOKIE, "")
        .httpOnly(true)
        .secure(cookieSecure)
        .path(COOKIE_PATH)
        .maxAge(Duration.ZERO)
        .sameSite("Strict")
        .build();
  }
}
