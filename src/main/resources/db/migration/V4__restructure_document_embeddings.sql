TRUNCATE TABLE document_embeddings;
ALTER TABLE document_embeddings RENAME COLUMN disease_name TO target_name;
ALTER TABLE document_embeddings ADD COLUMN crop_name VARCHAR(50);
ALTER TABLE document_embeddings ADD COLUMN target_type VARCHAR(20);
ALTER TABLE document_embeddings ADD COLUMN chunk_type VARCHAR(50);
ALTER TABLE document_embeddings ADD COLUMN source_name VARCHAR(100);
