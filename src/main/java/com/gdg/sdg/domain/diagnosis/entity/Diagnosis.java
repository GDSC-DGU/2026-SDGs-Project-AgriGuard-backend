package com.gdg.sdg.domain.diagnosis.entity;

import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.user.entity.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
    name = "diagnoses",
    indexes = {
      @Index(name = "idx_diagnoses_user_id", columnList = "user_id"),
      @Index(name = "idx_diagnoses_crop_id", columnList = "crop_id"),
      @Index(name = "idx_diagnoses_diagnosed_at", columnList = "diagnosed_at")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diagnosis {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "crop_id", nullable = false)
  private Crop crop;

  @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
  private String imageUrl;

  @Column(length = 100)
  private String location;

  @Column(name = "primary_severity", nullable = false, length = 20)
  private String primarySeverity;

  @Builder.Default
  @Column(
      name = "treatment_status",
      nullable = false,
      length = 20,
      columnDefinition = "VARCHAR(20) DEFAULT '방제 필요'")
  private String treatmentStatus = "방제 필요";

  @Column(precision = 4, scale = 1)
  private BigDecimal temperature;

  @Column private Integer humidity;

  @Column(precision = 5, scale = 1)
  private BigDecimal precipitation;

  @CreationTimestamp
  @Column(name = "diagnosed_at", nullable = false, updatable = false)
  private LocalDateTime diagnosedAt;
}
