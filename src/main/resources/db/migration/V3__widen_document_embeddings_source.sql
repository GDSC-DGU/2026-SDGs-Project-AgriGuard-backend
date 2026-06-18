-- ============================================================
-- V3: document_embeddings.source 컬럼 길이 확장 (100 → 500)
-- NCPMS API URL이 100자를 초과하여 저장 실패하는 문제 수정
-- ============================================================
ALTER TABLE document_embeddings ALTER COLUMN source TYPE VARCHAR(500);
