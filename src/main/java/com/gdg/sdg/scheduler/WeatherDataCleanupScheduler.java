package com.gdg.sdg.scheduler;

import com.gdg.sdg.domain.weather.repository.WeatherDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * weather_data TTL 만료 레코드 자동 정리 스케줄러.
 *
 * 실행 주기: 매 정시 (cron = "0 0 * * * *")
 * expires_at < NOW() 인 레코드를 일괄 삭제한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherDataCleanupScheduler {

    private final WeatherDataRepository weatherDataRepository;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void deleteExpiredWeatherData() {
        LocalDateTime now = LocalDateTime.now();
        int deleted = weatherDataRepository.deleteAllExpiredBefore(now);
        if (deleted > 0) {
            log.info("[WeatherCleanup] 만료된 기상 데이터 {}건 삭제 완료 (기준시각: {})", deleted, now);
        }
    }
}
