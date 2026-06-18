package com.gdg.sdg.domain.embedding.service;

import com.gdg.sdg.domain.embedding.entity.DocumentEmbedding;
import com.gdg.sdg.domain.embedding.repository.DocumentEmbeddingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentLoadingService {

  private final EmbeddingService embeddingService;
  private final DocumentEmbeddingRepository documentEmbeddingRepository;

  @Transactional
  public void loadDocument(
      String content,
      String source,
      String targetName,
      String cropName,
      String targetType,
      String chunkType,
      String sourceName) {
    log.info(
        "Loading document: targetName={}, targetType={}, source={}",
        targetName,
        targetType,
        source);

    float[] embedding = embeddingService.embed(content);

    DocumentEmbedding document =
        DocumentEmbedding.builder()
            .content(content)
            .source(source)
            .targetName(targetName)
            .cropName(cropName)
            .targetType(targetType)
            .chunkType(chunkType)
            .sourceName(sourceName)
            .build();

    document.setEmbeddingFromFloats(embedding);
    documentEmbeddingRepository.save(document);

    log.info("Document loaded successfully: id={}", document.getId());
  }
}
