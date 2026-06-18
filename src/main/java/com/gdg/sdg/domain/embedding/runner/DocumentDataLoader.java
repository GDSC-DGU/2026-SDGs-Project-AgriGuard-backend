package com.gdg.sdg.domain.embedding.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.sdg.domain.embedding.repository.DocumentEmbeddingRepository;
import com.gdg.sdg.domain.embedding.service.DocumentLoadingService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test & !integration")
@RequiredArgsConstructor
public class DocumentDataLoader implements ApplicationRunner {

  private final DocumentEmbeddingRepository documentEmbeddingRepository;
  private final DocumentLoadingService documentLoadingService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public void run(ApplicationArguments args) throws Exception {
    log.info("Starting to load agricultural documents...");

    try {
      ClassPathResource resource = new ClassPathResource("data/agricultural-docs.jsonl");

      // Count lines first to check if already loaded
      int totalLines = 0;
      try (BufferedReader counter =
          new BufferedReader(
              new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
        while (counter.readLine() != null) {
          totalLines++;
        }
      }

      long count = documentEmbeddingRepository.count();
      if (count >= totalLines) {
        log.info("Document embeddings already loaded ({}). Skipping.", count);
        return;
      }
      if (count > 0) {
        log.info("Partial load detected ({}/{}). Clearing and reloading.", count, totalLines);
        documentEmbeddingRepository.deleteAll();
      }

      log.info("Loading {} documents...", totalLines);

      int loaded = 0;
      try (BufferedReader reader =
          new BufferedReader(
              new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
        String line;
        while ((line = reader.readLine()) != null) {
          line = line.trim();
          if (line.isEmpty()) {
            continue;
          }

          JsonNode node = objectMapper.readTree(line);
          String content = textOrNull(node, "content");
          String sourceUrl = textOrNull(node, "sourceUrl");
          String targetName = textOrNull(node, "targetName");
          String cropName = textOrNull(node, "cropName");
          String targetType = textOrNull(node, "targetType");
          String chunkType = textOrNull(node, "chunkType");
          String sourceName = textOrNull(node, "sourceName");

          if (content != null && targetName != null) {
            documentLoadingService.loadDocument(
                content, sourceUrl, targetName, cropName, targetType, chunkType, sourceName);
            loaded++;
          } else {
            log.warn("Skipping document with missing content or targetName");
          }
        }
      }

      log.info("Successfully loaded {} documents", loaded);

    } catch (IOException e) {
      log.error("Failed to load agricultural documents", e);
      throw new RuntimeException("Failed to load agricultural documents", e);
    }
  }

  private String textOrNull(JsonNode node, String field) {
    JsonNode value = node.get(field);
    return (value != null && !value.isNull()) ? value.asText() : null;
  }
}
