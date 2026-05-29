package com.gdg.sdg.domain.diagnosis.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.*;

@Entity
@Table(
    name = "diagnosis_results",
    indexes = {@Index(name = "idx_diagnosis_results_diagnosis_id", columnList = "diagnosis_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisResult {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "diagnosis_id", nullable = false)
  private Diagnosis diagnosis;

  @Column(name = "disease_name", nullable = false, length = 100)
  private String diseaseName;

  @Column(name = "disease_name_kr", nullable = false, length = 100)
  private String diseaseNameKr;

  @Column(nullable = false, precision = 5, scale = 2)
  private BigDecimal confidence;

  @Column(nullable = false, length = 20)
  private String severity;

  @Column(name = "lesion_x", precision = 5, scale = 2)
  private BigDecimal lesionX;

  @Column(name = "lesion_y", precision = 5, scale = 2)
  private BigDecimal lesionY;

  @Column(name = "lesion_w", precision = 5, scale = 2)
  private BigDecimal lesionW;

  @Column(name = "lesion_h", precision = 5, scale = 2)
  private BigDecimal lesionH;

  @Builder.Default
  @Column(name = "rank", nullable = false)
  private Integer rank = 1;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(length = 255)
  private String source;
}
