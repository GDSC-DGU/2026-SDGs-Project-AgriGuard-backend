package com.gdg.sdg.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class FlywayMigrationTest extends BaseIntegrationTest {

  @Autowired private Flyway flyway;

  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  void allMigrationsAppliedSuccessfully() {
    MigrationInfo[] applied = flyway.info().applied();

    assertThat(applied).hasSizeGreaterThanOrEqualTo(2);

    for (MigrationInfo info : applied) {
      assertThat(info.getState()).isEqualTo(MigrationState.SUCCESS);
    }
  }

  @Test
  void v1CreatesBaseSchema() {
    MigrationInfo[] applied = flyway.info().applied();

    assertThat(applied[0].getVersion().toString()).isEqualTo("1");
    assertThat(applied[0].getDescription()).isEqualTo("init schema");
  }

  @Test
  void v2CreatesUpdateSchema() {
    MigrationInfo[] applied = flyway.info().applied();

    assertThat(applied[1].getVersion().toString()).isEqualTo("2");
  }

  @Test
  void cropsTableHasInitialData() {
    Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM crops", Integer.class);

    assertThat(count).isEqualTo(11);
  }

  @Test
  void cropsTableContainsExpectedEntries() {
    var names = jdbcTemplate.queryForList("SELECT name FROM crops ORDER BY id", String.class);

    assertThat(names).contains("고추", "토마토", "오이", "배추", "무", "애호박", "양배추", "콩", "파", "호박", "기타");
  }
}
