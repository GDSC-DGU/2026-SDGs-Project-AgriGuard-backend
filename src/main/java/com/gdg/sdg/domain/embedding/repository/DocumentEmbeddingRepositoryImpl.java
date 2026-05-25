package com.gdg.sdg.domain.embedding.repository;

import com.gdg.sdg.domain.embedding.entity.DocumentEmbedding;
import com.gdg.sdg.global.util.VectorUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA 커스텀 구현체.
 * 이름 규칙: DocumentEmbeddingRepository + Impl → 자동 감지됨.
 *
 * pgvector `<=>` (cosine distance) 연산자를 사용한 유사도 검색.
 * embedding 파라미터는 문자열 형태("[x,y,z]")로 CAST하여 PostgreSQL에 전달.
 */
public class DocumentEmbeddingRepositoryImpl implements DocumentEmbeddingRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
    public List<DocumentEmbedding> findSimilarByEmbedding(float[] embedding,
                                                          String diseaseName,
                                                          int limit) {
        String vectorStr = VectorUtils.toVectorString(embedding);

        /*
         * native query: embedding::text 로 SELECT 해야 Hibernate String 필드에
         * 정상 매핑됨 (@ColumnTransformer read 는 JPQL 전용).
         * vector 리터럴은 float[] 변환값이므로 SQL injection 위험 없음.
         */
        String selectClause =
            "SELECT id::text, content, embedding::text, source, disease_name, created_at " +
            "FROM document_embeddings ";

        Query query;

        if (diseaseName != null) {
            String sql = selectClause +
                "WHERE disease_name = ? " +
                "ORDER BY embedding <=> CAST(? AS vector) " +
                "LIMIT ?";
            query = em.createNativeQuery(sql);
            query.setParameter(1, diseaseName);
            query.setParameter(2, vectorStr);
            query.setParameter(3, limit);
        } else {
            String sql = selectClause +
                "ORDER BY embedding <=> CAST(? AS vector) " +
                "LIMIT ?";
            query = em.createNativeQuery(sql);
            query.setParameter(1, vectorStr);
            query.setParameter(2, limit);
        }

        List<Object[]> rows = query.getResultList();
        List<DocumentEmbedding> results = new ArrayList<>(rows.size());

        for (Object[] row : rows) {
            DocumentEmbedding doc = new DocumentEmbedding();
            doc.setId(UUID.fromString((String) row[0]));
            doc.setContent((String) row[1]);
            doc.setEmbedding((String) row[2]);          // "[x,y,z]" 형식
            doc.setSource((String) row[3]);
            doc.setDiseaseName((String) row[4]);
            if (row[5] instanceof Timestamp ts) {
                doc.setCreatedAt(ts.toLocalDateTime());
            }
            results.add(doc);
        }

        return results;
    }
}
