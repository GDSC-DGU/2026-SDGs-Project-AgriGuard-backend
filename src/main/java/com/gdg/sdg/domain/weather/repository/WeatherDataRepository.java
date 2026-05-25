package com.gdg.sdg.domain.weather.repository;

import com.gdg.sdg.domain.weather.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface WeatherDataRepository extends JpaRepository<WeatherData, UUID> {

    /** 격자 좌표 + 예보 시각으로 단건 캐시 조회 */
    Optional<WeatherData> findByNxAndNyAndForecastTime(
            int nx, int ny, LocalDateTime forecastTime);

    /** 만료 전 최신 예보 조회 */
    Optional<WeatherData> findFirstByNxAndNyAndExpiresAtAfterOrderByForecastTimeDesc(
            int nx, int ny, LocalDateTime now);

    /** TTL 만료 레코드 삭제 — WeatherDataCleanupScheduler 에서 호출 */
    @Modifying
    @Query("DELETE FROM WeatherData w WHERE w.expiresAt < :now")
    int deleteAllExpiredBefore(@Param("now") LocalDateTime now);
}
