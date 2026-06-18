package com.gdg.sdg.domain.embedding.entity;

import com.gdg.sdg.global.util.VectorUtils;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "document_embeddings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentEmbedding {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String content;

  /**
   * PostgreSQL vector(768) 타입. - 읽기: embedding::text → "[x,y,z]" 형식 문자열 - 쓰기: ?::vector → 문자열을
   * vector 타입으로 캐스팅
   */
  @ColumnTransformer(read = "embedding::text", write = "?::vector")
  @Column(name = "embedding", nullable = false, columnDefinition = "vector(768)")
  private String embedding;

  @Column(length = 500)
  private String source;

  @Column(name = "target_name", length = 100)
  private String targetName;

  @Column(name = "crop_name", length = 50)
  private String cropName;

  @Column(name = "target_type", length = 20)
  private String targetType;

  @Column(name = "chunk_type", length = 50)
  private String chunkType;

  @Column(name = "source_name", length = 100)
  private String sourceName;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  // ── 편의 메서드 ──────────────────────────────────────────

  public float[] getEmbeddingAsFloats() {
    return VectorUtils.fromVectorString(this.embedding);
  }

  public void setEmbeddingFromFloats(float[] floats) {
    this.embedding = VectorUtils.toVectorString(floats);
  }
}
