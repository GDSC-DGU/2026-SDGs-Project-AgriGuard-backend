package com.gdg.sdg.domain.image.service;

import com.gdg.sdg.global.exception.ErrorCode;
import com.gdg.sdg.global.exception.ServiceException;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GcsStorageService {

  private final Storage storage;
  private final String bucketName;

  public GcsStorageService(Storage storage, @Value("${gcs.bucket-name}") String bucketName) {
    this.storage = storage;
    this.bucketName = bucketName;
  }

  public String upload(MultipartFile file) {
    String extension = extractExtension(file.getOriginalFilename());
    String objectName = "diagnoses/" + UUID.randomUUID() + "." + extension;

    try {
      BlobId blobId = BlobId.of(bucketName, objectName);
      BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(file.getContentType()).build();
      storage.create(blobInfo, file.getBytes());
    } catch (Exception e) {
      throw new ServiceException(ErrorCode.INTERNAL_ERROR);
    }

    return "https://storage.googleapis.com/" + bucketName + "/" + objectName;
  }

  private String extractExtension(String filename) {
    if (filename == null || !filename.contains(".")) {
      return "jpg";
    }
    return filename.substring(filename.lastIndexOf('.') + 1);
  }
}
