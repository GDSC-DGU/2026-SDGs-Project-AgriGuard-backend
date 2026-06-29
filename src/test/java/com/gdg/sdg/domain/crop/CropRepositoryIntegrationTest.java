package com.gdg.sdg.domain.crop;

import static org.assertj.core.api.Assertions.assertThat;

import com.gdg.sdg.domain.crop.entity.Crop;
import com.gdg.sdg.domain.crop.repository.CropRepository;
import com.gdg.sdg.integration.BaseIntegrationTest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class CropRepositoryIntegrationTest extends BaseIntegrationTest {

  @Autowired private CropRepository cropRepository;

  @Test
  void findAll_returnsInitialCrops() {
    List<Crop> crops = cropRepository.findAll();
    assertThat(crops).hasSize(11);
  }

  @Test
  void findByName_returnsMatchingCrop() {
    Optional<Crop> crop = cropRepository.findByName("토마토");

    assertThat(crop).isPresent();
    assertThat(crop.get().getName()).isEqualTo("토마토");
  }

  @Test
  void findByName_returnsEmptyForUnknown() {
    Optional<Crop> crop = cropRepository.findByName("알 수 없는 작물");
    assertThat(crop).isEmpty();
  }
}
