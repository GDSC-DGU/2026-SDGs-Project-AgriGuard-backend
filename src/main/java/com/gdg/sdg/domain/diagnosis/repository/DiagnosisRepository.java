package com.gdg.sdg.domain.diagnosis.repository;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, UUID> {

  Page<Diagnosis> findByUserIdOrderByDiagnosedAtDesc(UUID userId, Pageable pageable);

  List<Diagnosis> findByUserIdAndTreatmentStatusOrderByDiagnosedAtDesc(
      UUID userId, String treatmentStatus);

  Optional<Diagnosis> findByIdAndUserId(UUID id, UUID userId);

  long countByUserId(UUID userId);

  long countByUserIdAndDiagnosedAtAfter(UUID userId, LocalDateTime since);

  long countByUserIdAndTreatmentStatus(UUID userId, String treatmentStatus);

  @Modifying
  @Query(
      "UPDATE Diagnosis d SET d.treatmentStatus = :status WHERE d.id = :id AND d.user.id = :userId")
  int updateTreatmentStatus(
      @Param("id") UUID id, @Param("userId") UUID userId, @Param("status") String status);

  @Query(
      value =
          """
          SELECT d FROM Diagnosis d JOIN FETCH d.crop
          WHERE d.user.id = :userId
          AND (:cropId IS NULL OR d.crop.id = :cropId)
          AND (:severity IS NULL OR d.primarySeverity = :severity)
          AND (:treatmentStatus IS NULL OR d.treatmentStatus = :treatmentStatus)
          AND (:startDate IS NULL OR d.diagnosedAt >= :startDate)
          AND (:endDate IS NULL OR d.diagnosedAt <= :endDate)
          ORDER BY d.diagnosedAt DESC
          """,
      countQuery =
          """
          SELECT COUNT(d) FROM Diagnosis d
          WHERE d.user.id = :userId
          AND (:cropId IS NULL OR d.crop.id = :cropId)
          AND (:severity IS NULL OR d.primarySeverity = :severity)
          AND (:treatmentStatus IS NULL OR d.treatmentStatus = :treatmentStatus)
          AND (:startDate IS NULL OR d.diagnosedAt >= :startDate)
          AND (:endDate IS NULL OR d.diagnosedAt <= :endDate)
          """)
  Page<Diagnosis> findByFilters(
      @Param("userId") UUID userId,
      @Param("cropId") Integer cropId,
      @Param("severity") String severity,
      @Param("treatmentStatus") String treatmentStatus,
      @Param("startDate") LocalDateTime startDate,
      @Param("endDate") LocalDateTime endDate,
      Pageable pageable);

  @Query(
      """
      SELECT d FROM Diagnosis d
      JOIN FETCH d.crop
      WHERE d.id = :id AND d.user.id = :userId
      """)
  Optional<Diagnosis> findByIdAndUserIdWithCrop(@Param("id") UUID id, @Param("userId") UUID userId);

  @Query(
      """
      SELECT d FROM Diagnosis d JOIN FETCH d.crop
      WHERE d.user.id = :userId
      AND d.diagnosedAt BETWEEN :start AND :end
      ORDER BY d.diagnosedAt ASC
      """)
  List<Diagnosis> findByUserIdAndDiagnosedAtBetweenWithCrop(
      @Param("userId") UUID userId,
      @Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end);

  @Query(
      """
      SELECT d FROM Diagnosis d JOIN FETCH d.crop
      WHERE d.user.id <> :userId
      AND d.id IN (
        SELECT dr2.diagnosis.id FROM DiagnosisResult dr2
        WHERE dr2.diseaseName = :diseaseName AND dr2.rank = 1
      )
      ORDER BY d.diagnosedAt DESC
      """)
  List<Diagnosis> findSimilarCases(
      @Param("userId") UUID userId, @Param("diseaseName") String diseaseName, Pageable pageable);

  @Query(
      """
      SELECT MONTH(d.diagnosedAt) AS month,
             COUNT(d) AS totalCount,
             SUM(CASE WHEN d.primarySeverity = '심각' THEN 1 ELSE 0 END) AS severeCount,
             SUM(CASE WHEN d.treatmentStatus = '방제 완료' THEN 1 ELSE 0 END) AS treatmentCompletedCount
      FROM Diagnosis d
      WHERE d.user.id = :userId
      AND YEAR(d.diagnosedAt) = :year
      GROUP BY MONTH(d.diagnosedAt)
      ORDER BY MONTH(d.diagnosedAt)
      """)
  List<Object[]> findMonthlyStats(@Param("userId") UUID userId, @Param("year") int year);
}
