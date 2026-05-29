package com.gdg.sdg.domain.user.dto;

import com.gdg.sdg.domain.user.entity.User;
import java.time.LocalDate;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String name,
    String email,
    String phone,
    String location,
    String farmType,
    LocalDate joinedAt) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getName(),
        user.getEmail(),
        user.getPhone(),
        user.getLocation(),
        user.getFarmType(),
        user.getCreatedAt().toLocalDate());
  }
}
