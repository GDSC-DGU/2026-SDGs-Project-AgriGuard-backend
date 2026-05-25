package com.gdg.sdg.domain.embedding.repository;

import com.gdg.sdg.domain.embedding.entity.DocumentEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentEmbeddingRepository
        extends JpaRepository<DocumentEmbedding, UUID>,
                DocumentEmbeddingRepositoryCustom {

    List<DocumentEmbedding> findByDiseaseName(String diseaseName);

    List<DocumentEmbedding> findBySource(String source);

    void deleteByDiseaseName(String diseaseName);
}
