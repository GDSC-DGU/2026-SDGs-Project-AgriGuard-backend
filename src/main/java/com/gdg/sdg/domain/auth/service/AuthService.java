package com.gdg.sdg.domain.auth.service;

import com.gdg.sdg.domain.auth.dto.LoginRequest;
import com.gdg.sdg.domain.auth.dto.TokenPair;
import com.gdg.sdg.domain.token.entity.RefreshToken;
import com.gdg.sdg.domain.token.repository.RefreshTokenRepository;
import com.gdg.sdg.domain.user.dto.SignUpRequest;
import com.gdg.sdg.domain.user.dto.SignUpResponse;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.ServiceException;
import com.gdg.sdg.global.jwt.JwtProvider;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtProvider jwtProvider;

  @Value("${jwt.refresh-token-expiration}")
  private long refreshTokenExpiration;

  @Transactional
  public SignUpResponse signup(SignUpRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new ServiceException(ErrorCode.DUPLICATE_EMAIL);
    }
    User user =
        User.builder()
            .email(request.email())
            .passwordHash(passwordEncoder.encode(request.password()))
            .name(request.name())
            .phone(request.phone())
            .location(request.location())
            .farmType(request.farmType())
            .build();
    User saved = userRepository.save(user);
    return new SignUpResponse(saved.getId(), saved.getEmail(), saved.getName());
  }

  @Transactional
  public TokenPair login(LoginRequest request) {
    User user =
        userRepository
            .findByEmail(request.email())
            .orElseThrow(() -> new ServiceException(ErrorCode.USER_NOT_FOUND));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new ServiceException(ErrorCode.INVALID_PASSWORD);
    }

    refreshTokenRepository.deleteAllExpiredBefore(LocalDateTime.now());

    String accessToken = jwtProvider.generateAccessToken(user.getEmail());
    String rawRefreshToken = UUID.randomUUID().toString();
    LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000);

    refreshTokenRepository.save(
        RefreshToken.builder().user(user).token(rawRefreshToken).expiresAt(expiresAt).build());

    return new TokenPair(accessToken, rawRefreshToken);
  }

  @Transactional
  public TokenPair refresh(String rawRefreshToken) {
    RefreshToken stored =
        refreshTokenRepository
            .findByToken(rawRefreshToken)
            .orElseThrow(() -> new ServiceException(ErrorCode.INVALID_REFRESH_TOKEN));

    if (stored.getExpiresAt().isBefore(LocalDateTime.now())) {
      refreshTokenRepository.deleteByToken(rawRefreshToken);
      throw new ServiceException(ErrorCode.EXPIRED_REFRESH_TOKEN);
    }

    // lazy 연관 로드 후 bulk delete 실행
    User user = stored.getUser();
    refreshTokenRepository.deleteByToken(rawRefreshToken);

    String newAccessToken = jwtProvider.generateAccessToken(user.getEmail());
    String newRawRefreshToken = UUID.randomUUID().toString();
    LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000);

    refreshTokenRepository.save(
        RefreshToken.builder().user(user).token(newRawRefreshToken).expiresAt(expiresAt).build());

    return new TokenPair(newAccessToken, newRawRefreshToken);
  }

  @Transactional
  public void logout(String rawRefreshToken) {
    refreshTokenRepository
        .findByToken(rawRefreshToken)
        .ifPresent(rt -> refreshTokenRepository.deleteByToken(rawRefreshToken));
  }
}
