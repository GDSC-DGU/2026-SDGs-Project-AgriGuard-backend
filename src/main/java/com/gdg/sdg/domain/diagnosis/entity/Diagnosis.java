package com.gdg.sdg.domain.diagnosis.entity;

import com.gdg.sdg.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "diagnoses",
    indexes = {
        @Index(name = "idx_diagnoses_user_id",      columnList = "user_id"),
        @Index(name = "idx_diagnoses_diagnosed_at", columnList = "diagnosed_at")
    }
)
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

    @Column(name = "crop_name", nullable = false, length = 100)
    private String cropName;

    @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
    private String imageUrl;

    @Column(length = 100)
    private String location;

    @Column(name = "primary_severity", nullable = false, length = 20)
    private String primarySeverity;

    @Builder.Default
    @Column(name = "treatment_status", nullable = false, length = 20,
            columnDefinition = "VARCHAR(20) DEFAULT '방제 필요'")
    private String treatmentStatus = "방제 필요";

    @CreationTimestamp
    @Column(name = "diagnosed_at", nullable = false, updatable = false)
    private LocalDateTime diagnosedAt;
}
