package com.gdg.sdg.domain.diagnosis.client;

import com.gdg.sdg.domain.diagnosis.dto.AiPredictResponse;
import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@Component
public class AiDiagnosisClient {

  private final RestClient restClient;

  public AiDiagnosisClient(@Value("${ai.diagnosis.base-url}") String baseUrl) {
    this.restClient = RestClient.builder().baseUrl(baseUrl).build();
  }

  public AiPredictResponse predict(MultipartFile file, String cropName) {
    try {
      MultipartBodyBuilder builder = new MultipartBodyBuilder();
      builder
          .part(
              "file",
              new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                  return file.getOriginalFilename();
                }
              })
          .contentType(MediaType.parseMediaType(file.getContentType()));
      builder.part("crop", cropName);
      builder.part("detailed", "true");

      return restClient
          .post()
          .uri("/predict")
          .contentType(MediaType.MULTIPART_FORM_DATA)
          .body(builder.build())
          .retrieve()
          .body(AiPredictResponse.class);
    } catch (ResourceAccessException e) {
      throw new ServiceException(ErrorCode.AI_SERVICE_UNAVAILABLE);
    } catch (Exception e) {
      throw new ServiceException(ErrorCode.AI_REQUEST_INVALID);
    }
  }
}
