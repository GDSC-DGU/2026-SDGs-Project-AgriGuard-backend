package com.gdg.sdg.domain.treatment.repository;

import com.gdg.sdg.domain.treatment.entity.TreatmentStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TreatmentStepRepository extends JpaRepository<TreatmentStep, UUID> {

    /** 질병 영문명으로 방제 단계 목록 조회 — step_order 오름차순 */
    List<TreatmentStep> findByDiseaseNameOrderByStepOrderAsc(String diseaseName);

    boolean existsByDiseaseName(String diseaseName);

    void deleteByDiseaseName(String diseaseName);
}
