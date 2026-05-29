package com.gdg.sdg.domain.crop.controller;

import com.gdg.sdg.domain.crop.dto.CropResponse;
import com.gdg.sdg.domain.crop.service.CropService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/crops")
@RequiredArgsConstructor
public class CropController {

  private final CropService cropService;

  @GetMapping
  public ResponseEntity<List<CropResponse>> getAllCrops() {
    return ResponseEntity.ok(cropService.getAllCrops());
  }
}
