package com.gdg.sdg.domain.chat.service;

import com.gdg.sdg.domain.embedding.entity.DocumentEmbedding;
import com.gdg.sdg.domain.embedding.repository.DocumentEmbeddingRepository;
import com.gdg.sdg.domain.embedding.service.EmbeddingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RagService {

  private final EmbeddingService embeddingService;
  private final DocumentEmbeddingRepository documentEmbeddingRepository;

  public String retrieveContext(String question, String targetName) {
    float[] questionEmbedding = embeddingService.embed(question);

    List<DocumentEmbedding> similarDocs =
        documentEmbeddingRepository.findSimilarByEmbedding(questionEmbedding, targetName, 3);

    if (similarDocs.isEmpty()) {
      return "";
    }

    StringBuilder context = new StringBuilder();
    context.append("관련 참고 자료:\n\n");
    for (int i = 0; i < similarDocs.size(); i++) {
      DocumentEmbedding doc = similarDocs.get(i);
      context
          .append(i + 1)
          .append(". ")
          .append(doc.getContent())
          .append("\n(출처: ")
          .append(doc.getSource())
          .append(")\n\n");
    }

    return context.toString();
  }
}
