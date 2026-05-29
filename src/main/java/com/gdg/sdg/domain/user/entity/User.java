package com.gdg.sdg.domain.user.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @Column(nullable = false, unique = true, length = 255)
  private String email;

  @Column(name = "password_hash", nullable = false, length = 255)
  private String passwordHash;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(length = 20)
  private String phone;

  @Column(length = 100)
  private String location;

  @Column(name = "farm_type", length = 50)
  private String farmType;

  @Builder.Default
  @Column(
      name = "notify_diagnosis_result",
      nullable = false,
      columnDefinition = "BOOLEAN DEFAULT true")
  private Boolean notifyDiagnosisResult = true;

  @Builder.Default
  @Column(
      name = "notify_treatment_reminder",
      nullable = false,
      columnDefinition = "BOOLEAN DEFAULT true")
  private Boolean notifyTreatmentReminder = true;

  @Builder.Default
  @Column(
      name = "notify_weather_alert",
      nullable = false,
      columnDefinition = "BOOLEAN DEFAULT false")
  private Boolean notifyWeatherAlert = false;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}
