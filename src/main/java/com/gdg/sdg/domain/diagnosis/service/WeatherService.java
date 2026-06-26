package com.gdg.sdg.domain.diagnosis.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class WeatherService {

  private final RestClient geocodingClient;
  private final RestClient forecastClient;

  public WeatherService() {
    this.geocodingClient =
        RestClient.builder().baseUrl("https://geocoding-api.open-meteo.com").build();
    this.forecastClient = RestClient.builder().baseUrl("https://api.open-meteo.com").build();
  }

  public WeatherData fetchWeather(String location) {
    try {
      String city = extractCity(location);
      if (city == null) {
        return null;
      }

      Map<String, Object> geoResponse =
          geocodingClient
              .get()
              .uri("/v1/search?name={city}&count=1&language=ko", city)
              .retrieve()
              .body(new ParameterizedTypeReference<>() {});

      if (geoResponse == null || !geoResponse.containsKey("results")) {
        log.warn("Geocoding 결과 없음: {}", city);
        return null;
      }

      @SuppressWarnings("unchecked")
      List<Map<String, Object>> results = (List<Map<String, Object>>) geoResponse.get("results");
      if (results.isEmpty()) {
        return null;
      }

      double latitude = ((Number) results.get(0).get("latitude")).doubleValue();
      double longitude = ((Number) results.get(0).get("longitude")).doubleValue();

      Map<String, Object> forecastResponse =
          forecastClient
              .get()
              .uri(
                  "/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,precipitation",
                  latitude,
                  longitude)
              .retrieve()
              .body(new ParameterizedTypeReference<>() {});

      if (forecastResponse == null || !forecastResponse.containsKey("current")) {
        log.warn("Forecast 결과 없음: lat={}, lon={}", latitude, longitude);
        return null;
      }

      @SuppressWarnings("unchecked")
      Map<String, Object> current = (Map<String, Object>) forecastResponse.get("current");

      BigDecimal temperature = toBigDecimal(current.get("temperature_2m"));
      Integer humidity = toInteger(current.get("relative_humidity_2m"));
      BigDecimal precipitation = toBigDecimal(current.get("precipitation"));

      return new WeatherData(temperature, humidity, precipitation);
    } catch (Exception e) {
      log.warn("날씨 조회 실패 (location={}): {}", location, e.getMessage());
      return null;
    }
  }

  private String extractCity(String location) {
    if (location == null || location.isBlank()) {
      return null;
    }
    String[] parts = location.trim().split("\\s+");
    return parts[parts.length - 1];
  }

  private BigDecimal toBigDecimal(Object value) {
    if (value == null) return null;
    return BigDecimal.valueOf(((Number) value).doubleValue());
  }

  private Integer toInteger(Object value) {
    if (value == null) return null;
    return ((Number) value).intValue();
  }

  public record WeatherData(BigDecimal temperature, Integer humidity, BigDecimal precipitation) {}
}
