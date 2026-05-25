package com.gdg.sdg.domain.diagnosis.repository;

import com.gdg.sdg.domain.diagnosis.entity.DiagnosisResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DiagnosisResultRepository extends JpaRepository<DiagnosisResult, UUID> {

    /** 진단 ID별 결과 목록 — rank 오름차순 (1=최상위) */
    List<DiagnosisResult> findByDiagnosisIdOrderByRankAsc(UUID diagnosisId);

    /** 1위 결과만 조회 */
    Optional<DiagnosisResult> findFirstByDiagnosisIdOrderByRankAsc(UUID diagnosisId);

    void deleteByDiagnosisId(UUID diagnosisId);
}
