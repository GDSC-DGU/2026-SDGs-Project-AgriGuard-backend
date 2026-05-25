package com.gdg.sdg.domain.embedding.repository;

import com.gdg.sdg.domain.embedding.entity.DocumentEmbedding;

import java.util.List;

public interface DocumentEmbeddingRepositoryCustom {

    /**
     * pgvector cosine distance 유사도 검색.
     *
     * @param embedding   쿼리 벡터 (768차원, Gemini Embedding 출력)
     * @param diseaseName 질병명 필터 — null 이면 전체 문서 대상으로 검색
     * @param limit       반환할 최대 문서 수
     * @return cosine 거리 오름차순으로 정렬된 문서 목록
     */
    List<DocumentEmbedding> findSimilarByEmbedding(float[] embedding,
                                                   String diseaseName,
                                                   int limit);
}
