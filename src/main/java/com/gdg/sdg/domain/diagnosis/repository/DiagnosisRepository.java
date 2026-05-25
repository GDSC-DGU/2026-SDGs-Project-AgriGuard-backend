package com.gdg.sdg.domain.diagnosis.repository;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, UUID> {

    Page<Diagnosis> findByUserIdOrderByDiagnosedAtDesc(UUID userId, Pageable pageable);

    List<Diagnosis> findByUserIdAndTreatmentStatusOrderByDiagnosedAtDesc(
            UUID userId, String treatmentStatus);

    Optional<Diagnosis> findByIdAndUserId(UUID id, UUID userId);

    long countByUserId(UUID userId);

    long countByUserIdAndDiagnosedAtAfter(UUID userId, LocalDateTime since);

    @Modifying
    @Query("UPDATE Diagnosis d SET d.treatmentStatus = :status WHERE d.id = :id AND d.user.id = :userId")
    int updateTreatmentStatus(
            @Param("id")     UUID id,
            @Param("userId") UUID userId,
            @Param("status") String status);
}
