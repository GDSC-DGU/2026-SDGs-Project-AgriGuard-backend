package com.gdg.sdg.domain.diagnosis.dto;

import com.gdg.sdg.domain.diagnosis.entity.Diagnosis;
import java.math.BigDecimal;

public record WeatherInfo(BigDecimal temperature, Integer humidity, BigDecimal precipitation) {

  public static WeatherInfo from(Diagnosis diagnosis) {
    return new WeatherInfo(
        diagnosis.getTemperature(), diagnosis.getHumidity(), diagnosis.getPrecipitation());
  }
}
