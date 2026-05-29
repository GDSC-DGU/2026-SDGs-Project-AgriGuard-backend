package com.gdg.sdg.domain.crop.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.gdg.sdg.domain.crop.dto.CropResponse;
import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.crop.repository.CropRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CropServiceTest {

  @Mock private CropRepository cropRepository;
  @InjectMocks private CropService cropService;

  @Test
  void getAllCrops_returnsCropList() {
    Crop crop1 = Crop.builder().id(1).name("고추").build();
    Crop crop2 = Crop.builder().id(2).name("토마토").build();
    given(cropRepository.findAll()).willReturn(List.of(crop1, crop2));

    List<CropResponse> result = cropService.getAllCrops();

    assertThat(result).hasSize(2);
    assertThat(result.get(0).id()).isEqualTo(1);
    assertThat(result.get(0).name()).isEqualTo("고추");
    assertThat(result.get(1).name()).isEqualTo("토마토");
  }

  @Test
  void getAllCrops_emptyList() {
    given(cropRepository.findAll()).willReturn(List.of());

    List<CropResponse> result = cropService.getAllCrops();

    assertThat(result).isEmpty();
  }
}
