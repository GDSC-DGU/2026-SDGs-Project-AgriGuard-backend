# ERD (Entity Relationship Diagram)

> 팜케어 AI Backend 데이터베이스 설계

## 목차

- [테이블 목록](#테이블-목록)
- [테이블 관계 요약](#테이블-관계-요약)
- [1. users](#1-users)
- [2. refresh_tokens](#2-refresh_tokens)
- [3. crops](#3-crops)
- [4. diagnoses](#4-diagnoses)
- [5. diagnosis_results](#5-diagnosis_results)
- [6. treatment_steps](#6-treatment_steps)
- [7. weather_data](#7-weather_data)
- [8. chat_sessions](#8-chat_sessions)
- [9. chat_messages](#9-chat_messages)
- [10. document_embeddings](#10-document_embeddings)

---

## 테이블 목록

| # | 테이블 | 설명 |
|---|--------|------|
| 1 | users | 회원 정보 + 알림 설정 |
| 2 | refresh_tokens | JWT RefreshToken 관리 |
| 3 | crops | 작물 목록 (마스터 데이터) |
| 4 | diagnoses | 진단 기록 |
| 5 | diagnosis_results | 진단 결과 후보 (질병별) |
| 6 | treatment_steps | 방제 단계 |
| 7 | weather_data | 기상 데이터 (TTL 적용) |
| 8 | chat_sessions | 채팅 세션 |
| 9 | chat_messages | 채팅 메시지 |
| 10 | document_embeddings | RAG 벡터 저장 (pgvector) |

---

## 테이블 관계 요약

```
users
  ├── refresh_tokens      (1:N, CASCADE DELETE)
  ├── diagnoses           (1:N, CASCADE DELETE)
  │     └── diagnosis_results   (1:N, CASCADE DELETE)
  └── chat_sessions       (1:N, CASCADE DELETE)
        └── chat_messages       (1:N, CASCADE DELETE)

crops ──── diagnoses              (1:N, crop_id FK)
diagnoses ──── chat_sessions       (1:N, SET NULL on DELETE)
diagnosis_results ── treatment_steps  (N:1, disease_name 참조, FK 없음)
weather_data                        (독립 테이블, nx/ny 기반 조회)
document_embeddings                 (독립 테이블, pgvector 유사도 검색)
```

---

## 1. users

회원 기본 정보 + 알림 설정 테이블

```sql
CREATE TABLE users (
  id                        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email                     VARCHAR(255) NOT NULL UNIQUE,
  password_hash             VARCHAR(255) NOT NULL,
  name                      VARCHAR(100) NOT NULL,
  phone                     VARCHAR(20),
  location                  VARCHAR(100),
  farm_type                 VARCHAR(50),
  notify_diagnosis_result   BOOLEAN NOT NULL DEFAULT true,
  notify_treatment_reminder BOOLEAN NOT NULL DEFAULT true,
  notify_weather_alert      BOOLEAN NOT NULL DEFAULT false,
  created_at                TIMESTAMP NOT NULL DEFAULT now(),
  updated_at                TIMESTAMP NOT NULL DEFAULT now()
);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 사용자 고유 ID |
| email | VARCHAR(255) | NOT NULL, UNIQUE | 로그인 이메일 |
| password_hash | VARCHAR(255) | NOT NULL | bcrypt 해시 |
| name | VARCHAR(100) | NOT NULL | 표시 이름 |
| phone | VARCHAR(20) | NULL | 전화번호 |
| location | VARCHAR(100) | NULL | 농장 위치 (시군구) |
| farm_type | VARCHAR(50) | NULL | 재배 유형 |
| notify_diagnosis_result | BOOLEAN | NOT NULL, DEFAULT true | 진단 결과 알림 |
| notify_treatment_reminder | BOOLEAN | NOT NULL, DEFAULT true | 방제 리마인더 알림 |
| notify_weather_alert | BOOLEAN | NOT NULL, DEFAULT false | 기상 이상 알림 |
| created_at | TIMESTAMP | NOT NULL | 가입일시 |
| updated_at | TIMESTAMP | NOT NULL | 정보 수정일시 |

---

## 2. refresh_tokens

JWT RefreshToken 단회용 저장 테이블

```sql
CREATE TABLE refresh_tokens (
  id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token      VARCHAR(512) NOT NULL UNIQUE,
  expires_at TIMESTAMP NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 토큰 레코드 ID |
| user_id | UUID | FK → users.id | 소유 사용자 |
| token | VARCHAR(512) | NOT NULL, UNIQUE | 해시된 RefreshToken 값 |
| expires_at | TIMESTAMP | NOT NULL | 만료 시각 (7일) |
| created_at | TIMESTAMP | NOT NULL | 발급 일시 |

---

## 3. crops

작물 목록 마스터 테이블

```sql
CREATE TABLE crops (
  id         SERIAL PRIMARY KEY,
  name       VARCHAR(100) NOT NULL UNIQUE,
  created_at TIMESTAMP NOT NULL DEFAULT now()
);

INSERT INTO crops (name) VALUES
  ('고추'), ('토마토'), ('딸기'), ('오이'), ('감자'),
  ('배추'), ('상추'), ('파프리카'), ('가지'), ('수박');
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | SERIAL | PK | 작물 고유 ID (자동 증가) |
| name | VARCHAR(100) | NOT NULL, UNIQUE | 작물명 |
| created_at | TIMESTAMP | NOT NULL | 등록일시 |

---

## 4. diagnoses

진단 요청 및 결과 메타 테이블

```sql
CREATE TABLE diagnoses (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  crop_id          INTEGER NOT NULL REFERENCES crops(id),
  image_url        TEXT NOT NULL,
  location         VARCHAR(100),
  primary_severity VARCHAR(20) NOT NULL,
  treatment_status VARCHAR(20) NOT NULL DEFAULT '방제 필요',
  temperature      NUMERIC(4,1),
  humidity         INTEGER,
  precipitation    NUMERIC(5,1),
  diagnosed_at     TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_diagnoses_user_id ON diagnoses(user_id);
CREATE INDEX idx_diagnoses_crop_id ON diagnoses(crop_id);
CREATE INDEX idx_diagnoses_diagnosed_at ON diagnoses(diagnosed_at);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 진단 고유 ID |
| user_id | UUID | FK → users.id | 진단 요청 사용자 |
| crop_id | INTEGER | FK → crops.id, NOT NULL | 작물 ID |
| image_url | TEXT | NOT NULL | Supabase Storage 이미지 URL |
| location | VARCHAR(100) | NULL | 진단 위치 (시군구) |
| primary_severity | VARCHAR(20) | NOT NULL | 대표 심각도 (경미/보통/심각) |
| treatment_status | VARCHAR(20) | NOT NULL | 방제 상태 (방제 필요/방제 완료) |
| temperature | NUMERIC(4,1) | NULL | 진단 시점 기온 (°C) |
| humidity | INTEGER | NULL | 진단 시점 습도 (%) |
| precipitation | NUMERIC(5,1) | NULL | 진단 시점 강수량 (mm) |
| diagnosed_at | TIMESTAMP | NOT NULL | 진단 일시 |

> `treatment_status`: 기본값 '방제 필요'. `PATCH /diagnoses/{id}/treatment-status`로 변경.
>
> 기상 데이터: 진단 요청 시 현재 기상 정보를 스냅샷으로 저장. `weather_data`는 TTL로 삭제되므로 별도 보관.

---

## 5. diagnosis_results

단일 진단에 대한 질병 후보 목록 (진단 결과 목록)

```sql
CREATE TABLE diagnosis_results (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  diagnosis_id    UUID NOT NULL REFERENCES diagnoses(id) ON DELETE CASCADE,
  disease_name    VARCHAR(100) NOT NULL,
  disease_name_kr VARCHAR(100) NOT NULL,
  confidence      NUMERIC(5,2) NOT NULL,
  severity        VARCHAR(20) NOT NULL,
  description     TEXT,
  lesion_x        NUMERIC(5,2),
  lesion_y        NUMERIC(5,2),
  lesion_w        NUMERIC(5,2),
  lesion_h        NUMERIC(5,2),
  rank            INTEGER NOT NULL DEFAULT 1,
  source          VARCHAR(255)
);

CREATE INDEX idx_diagnosis_results_diagnosis_id ON diagnosis_results(diagnosis_id);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 결과 고유 ID |
| diagnosis_id | UUID | FK → diagnoses.id | 소속 진단 |
| disease_name | VARCHAR(100) | NOT NULL | 영문 질병명 |
| disease_name_kr | VARCHAR(100) | NOT NULL | 한국어 질병명 |
| confidence | NUMERIC(5,2) | NOT NULL | 신뢰도 (0.00~100.00%) |
| severity | VARCHAR(20) | NOT NULL | 심각도 (경미/보통/심각) |
| description | TEXT | NULL | 병해 설명 |
| lesion_x | NUMERIC(5,2) | NULL | 병변 영역 X% |
| lesion_y | NUMERIC(5,2) | NULL | 병변 영역 Y% |
| lesion_w | NUMERIC(5,2) | NULL | 병변 영역 너비% |
| lesion_h | NUMERIC(5,2) | NULL | 병변 영역 높이% |
| rank | INTEGER | NOT NULL | 신뢰도 순위 (1=최상위) |
| source | VARCHAR(255) | NULL | 출처 (농촌진흥청 등) |

---

## 6. treatment_steps

질병별 방제 단계 정보 (농촌진흥청 기준, 크롤링 데이터)

> 크롤링 기준에 따라 변경 가능

```sql
CREATE TABLE treatment_steps (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  disease_name    VARCHAR(100) NOT NULL,
  step_order      INTEGER NOT NULL,
  title           VARCHAR(255) NOT NULL,
  description     TEXT NOT NULL,
  chemical        VARCHAR(255),
  created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_treatment_steps_disease ON treatment_steps(disease_name);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 방제 단계 ID |
| disease_name | VARCHAR(100) | NOT NULL | 질병 영문명 (diagnosis_results 참조키) |
| step_order | INTEGER | NOT NULL | 방제 단계 순서 |
| title | VARCHAR(255) | NOT NULL | 단계 제목 |
| description | TEXT | NOT NULL | 단계 설명 |
| chemical | VARCHAR(255) | NULL | 사용 농약명 |
| created_at | TIMESTAMP | NOT NULL | 데이터 적재일시 |

---

## 7. weather_data

기상청 Open API 수신 데이터 (TTL 기반 자동 삭제)

> 크롤링에 따라 수정 가능

```sql
CREATE TABLE weather_data (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  nx            INTEGER NOT NULL,
  ny            INTEGER NOT NULL,
  temperature   NUMERIC(4,1),
  humidity      INTEGER,
  precipitation NUMERIC(5,1),
  forecast_time TIMESTAMP NOT NULL,
  fetched_at    TIMESTAMP NOT NULL DEFAULT now(),
  expires_at    TIMESTAMP NOT NULL
);

CREATE UNIQUE INDEX idx_weather_nx_ny_time ON weather_data(nx, ny, forecast_time);
CREATE INDEX idx_weather_expires_at ON weather_data(expires_at);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 레코드 ID |
| nx | INTEGER | NOT NULL | 기상청 격자 X |
| ny | INTEGER | NOT NULL | 기상청 격자 Y |
| temperature | NUMERIC(4,1) | NULL | 기온 (°C) |
| humidity | INTEGER | NULL | 습도 (%) |
| precipitation | NUMERIC(5,1) | NULL | 강수량 (mm) |
| forecast_time | TIMESTAMP | NOT NULL | 예보 기준 시각 |
| fetched_at | TIMESTAMP | NOT NULL | API 수신 일시 |
| expires_at | TIMESTAMP | NOT NULL | 캐시 만료 시각 |

---

## 8. chat_sessions

채팅 세션 관리 (진단 연계 또는 자유 채팅)

```sql
CREATE TABLE chat_sessions (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  diagnosis_id UUID REFERENCES diagnoses(id) ON DELETE SET NULL,
  type         VARCHAR(20) NOT NULL DEFAULT 'free',
  title        VARCHAR(255),
  last_message TEXT,
  created_at   TIMESTAMP NOT NULL DEFAULT now(),
  updated_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_chat_sessions_user_id ON chat_sessions(user_id);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 세션 고유 ID |
| user_id | UUID | FK → users.id | 세션 소유 사용자 |
| diagnosis_id | UUID | FK → diagnoses.id, NULL | 연계 진단 ID (진단 채팅 시) |
| type | VARCHAR(20) | NOT NULL | 세션 유형 (diagnosis / free) |
| title | VARCHAR(255) | NULL | 세션 제목 (자동 생성 또는 질병명) |
| last_message | TEXT | NULL | 마지막 메시지 미리보기 (비정규화) |
| created_at | TIMESTAMP | NOT NULL | 세션 생성 일시 |
| updated_at | TIMESTAMP | NOT NULL | 마지막 활동 일시 |

---

## 9. chat_messages

채팅 메시지 저장

```sql
CREATE TABLE chat_messages (
  id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  session_id UUID NOT NULL REFERENCES chat_sessions(id) ON DELETE CASCADE,
  role       VARCHAR(10) NOT NULL,
  text       TEXT NOT NULL,
  verified   BOOLEAN DEFAULT false,
  source     VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_chat_messages_session_id ON chat_messages(session_id);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 메시지 고유 ID |
| session_id | UUID | FK → chat_sessions.id | 소속 세션 |
| role | VARCHAR(10) | NOT NULL | 발화자 (user / ai) |
| text | TEXT | NOT NULL | 메시지 내용 |
| verified | BOOLEAN | DEFAULT false | 검증된 출처 여부 |
| source | VARCHAR(255) | NULL | 출처 (농촌진흥청 등) |
| created_at | TIMESTAMP | NOT NULL | 전송 일시 |

---

## 10. document_embeddings

RAG 챗봇용 벡터 임베딩 저장 테이블 (pgvector 확장)

> 크롤링 데이터 기반 의미 검색에 사용, 추후 변경 가능

```sql
-- pgvector 확장 활성화 (Supabase 기본 제공)
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE document_embeddings (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  content      TEXT NOT NULL,
  embedding    vector(768) NOT NULL,
  source       VARCHAR(500),
  target_name  VARCHAR(100),
  crop_name    VARCHAR(50),
  target_type  VARCHAR(20),
  chunk_type   VARCHAR(50),
  source_name  VARCHAR(100),
  created_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX ON document_embeddings
  USING ivfflat (embedding vector_cosine_ops)
  WITH (lists = 100);
```

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | UUID | PK | 임베딩 레코드 ID |
| content | TEXT | NOT NULL | 원본 청크 텍스트 |
| embedding | vector(768) | NOT NULL | Gemini Embedding 벡터 (768차원) |
| source | VARCHAR(500) | NULL | 출처 URL 또는 경로 |
| target_name | VARCHAR(100) | NULL | 대상명 (질병명/해충명 등, 자유 채팅 시 전체 검색) |
| crop_name | VARCHAR(50) | NULL | 작물명 |
| target_type | VARCHAR(20) | NULL | 대상 유형 (disease, pest 등) |
| chunk_type | VARCHAR(50) | NULL | 청크 유형 (symptom, treatment 등) |
| source_name | VARCHAR(100) | NULL | 출처명 (농촌진흥청, NCPMS 등) |
| created_at | TIMESTAMP | NOT NULL | 적재 일시 |
