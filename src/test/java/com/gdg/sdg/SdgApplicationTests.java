package com.gdg.sdg;

import org.junit.jupiter.api.Test;

/**
 * 애플리케이션 컨텍스트 통합 테스트는 PostgreSQL이 필요합니다.
 * 실 DB 연결 테스트는 Testcontainers + @ActiveProfiles("integration") 을 사용하세요.
 */
class SdgApplicationTests {

    @Test
    void contextLoads() {
        // no-op: Spring context 로딩은 실 DB(Supabase/PostgreSQL) 환경에서 수행
    }
}
