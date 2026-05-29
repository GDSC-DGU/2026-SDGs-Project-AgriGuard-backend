package com.gdg.sdg.domain.crop.dto;

import com.gdg.sdg.domain.crop.entity.Crop;

public record CropResponse(Integer id, String name) {

  public static CropResponse from(Crop crop) {
    return new CropResponse(crop.getId(), crop.getName());
  }
}
