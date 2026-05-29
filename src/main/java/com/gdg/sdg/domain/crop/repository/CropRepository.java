package com.gdg.sdg.domain.crop.repository;

import com.gdg.sdg.domain.crop.entity.Crop;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CropRepository extends JpaRepository<Crop, Integer> {

  Optional<Crop> findByName(String name);
}
