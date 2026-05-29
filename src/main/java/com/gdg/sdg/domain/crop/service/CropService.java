package com.gdg.sdg.domain.crop.service;

import com.gdg.sdg.domain.crop.dto.CropResponse;
import com.gdg.sdg.domain.crop.repository.CropRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CropService {

  private final CropRepository cropRepository;

  public List<CropResponse> getAllCrops() {
    return cropRepository.findAll().stream().map(CropResponse::from).toList();
  }
}
