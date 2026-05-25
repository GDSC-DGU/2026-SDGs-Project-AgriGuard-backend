package com.gdg.sdg.domain.weather.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "weather_data",
    uniqueConstraints = {
        @UniqueConstraint(name = "idx_weather_nx_ny_time", columnNames = {"nx", "ny", "forecast_time"})
    },
    indexes = {
        @Index(name = "idx_weather_expires_at", columnList = "expires_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private Integer nx;

    @Column(nullable = false)
    private Integer ny;

    @Column(precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column
    private Integer humidity;

    @Column(precision = 5, scale = 1)
    private BigDecimal precipitation;

    @Column(name = "forecast_time", nullable = false)
    private LocalDateTime forecastTime;

    @CreationTimestamp
    @Column(name = "fetched_at", nullable = false, updatable = false)
    private LocalDateTime fetchedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}
