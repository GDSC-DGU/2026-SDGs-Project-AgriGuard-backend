<div align="center">

<img src="docs/images/logo.png" alt="AgriGuard Logo" width="160" />

# AgriGuard — Backend Server

**스마트폰 하나로 작물 질병을 진단하고, 맞춤 방제법을 제공하는 저비용 AI 농업 플랫폼**

<br/>

![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring_AI-2.0-6DB33F?style=flat-square&logo=spring&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL-3ECF8E?style=flat-square&logo=supabase&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-Upstash-DC382D?style=flat-square&logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=flat-square&logo=docker&logoColor=white)
![FastAPI](https://img.shields.io/badge/AI_Server-FastAPI-009688?style=flat-square&logo=fastapi&logoColor=white)
![GCS](https://img.shields.io/badge/GCS-Storage-4285F4?style=flat-square&logo=googlecloud&logoColor=white)
![Cloud Run](https://img.shields.io/badge/Cloud_Run-Deployed-4285F4?style=flat-square&logo=googlecloud&logoColor=white)

<br/>

<img src="docs/images/banner.jpeg" alt="AgriGuard Banner" width="720" />

</div>

<br/>

## 프로젝트 개요

현재 스마트팜 기술은 **높은 초기 구축 비용**, **기술 접근성 한계**, **질병 대응 의사결정의 어려움** 등으로 소규모 농가에서 활용이 제한된다.

**AgriGuard**는 이 문제를 해결하기 위해

> 스마트폰 이미지 + AI 질병 진단 + 날씨 데이터 + RAG 기반 챗봇

을 결합하여, 스마트팜 설비 없이도 정밀 농업 의사결정을 지원하는 플랫폼이다.

본 레포지토리는 해당 서비스의 **Spring Boot 기반 백엔드 서버**다.

---

## 스크린샷

<div align="center">

| AI 질병 진단 | RAG 챗봇 | 진단 기록 | 캘린더 / 통계 |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/screenshot-diagnosis.jpeg" width="180" /> | <img src="docs/images/screenshot-chatbot.jpeg" width="180" /> | <img src="docs/images/screenshot-records.jpeg" width="180" /> | <img src="docs/images/screenshot-calendar.jpeg" width="180" /> |
| YOLO + Gemini VLM 하이브리드 진단 | 농업 문서 기반 RAG 상담 | 작물/심각도별 필터링 | 월별 캘린더 + 심각도 추이 |

</div>

---

## 주요 기능

### 1. 작물 질병 진단

AI 서버(FastAPI)와 통신하여 업로드된 작물 이미지를 분석한다.

- YOLO v8 기반 10작물 19질병 객체 탐지 (confidence ≥ 0.35)
- YOLO 탐지 실패 시 Gemini 2.5 Flash VLM 제로샷 fallback
- 질병 종류 분류 및 신뢰도 순위 제공 (후보 최대 3개)
- 감염 면적 비율 기반 심각도 추정 (경미 / 보통 / 심각)
- 병변 위치 좌표 제공 (lesion bounding box, 이미지 대비 %)
- GCS에 진단 이미지 저장
- 한국어 병명 → 영문 키 매핑으로 치료법 자동 연결

### 2. AI 챗봇 (RAG 기반)

농촌진흥청 등 신뢰할 수 있는 출처의 데이터를 기반으로 AI 상담을 제공한다.

- 진단 연계 채팅 / 자유 채팅 세션 관리
- pgvector 기반 의미 유사도 검색 (768차원 Gemini Embedding)
- 응답 출처 표시 및 검증 여부 제공

### 3. 진단 기록 및 대시보드

사용자의 진단 이력을 관리하고 캘린더 / 통계 형태로 제공한다.

- 진단 기록 목록 조회 (작물 / 심각도 / 방제상태 필터링)
- 월별 캘린더 기록 및 특정 날짜 기록 조회
- 월별 통계 (전체 / 심각 / 방제완료 건수)
- 마이페이지 통계 요약 (총 진단 수, 월간 진단 수, 방제 완료 수)

### 4. 위치 기반 날씨 데이터

진단 생성 시 위치 정보를 기반으로 Open-Meteo API를 호출하여 환경 데이터를 자동 기록한다.

- 기온 / 습도 / 강수량 수집
- Open-Meteo Geocoding API로 도시명 → 위경도 변환
- Open-Meteo Forecast API로 현재 날씨 조회
- 날씨 조회 실패 시 null 처리 (진단 흐름에 영향 없음)

### 5. 방제 가이드

진단 결과를 기반으로 질병별 방제 단계와 대응 가이드를 제공한다.

- 질병별 방제 단계 순서 및 상세 설명
- 사용 농약 정보 제공
- 농촌진흥청 기준 크롤링 데이터 기반

### 6. 인증 및 사용자 관리

JWT 기반 인증 시스템으로 사용자를 관리한다.

- 회원가입 / 로그인 / 로그아웃
- AccessToken / RefreshToken 기반 토큰 관리
- 내 정보 조회 및 수정

---

## 시스템 아키텍처

```
┌──────────────────────────────────────────────────────────────────────┐
│                         Mobile App (Flutter)                         │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ REST API (HTTPS)
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│              Backend Server (Spring Boot 4.x · Cloud Run)            │
│                                                                      │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  ┌───────────┐  │
│  │  Auth / JWT  │  │  Diagnosis   │  │  Weather   │  │ Calendar  │  │
│  │  (Security)  │  │  Service     │  │  Service   │  │ Dashboard │  │
│  │              │  │  + GCS 업로드│  │(Open-Meteo)│  │ Statistics│  │
│  └──────────────┘  └──────┬───────┘  └─────┬──────┘  └───────────┘  │
│                           │                │                         │
│  ┌────────────────────────┼────────────────┼─────────────────────┐   │
│  │              Spring AI 2.0 Integration  │                     │   │
│  │                                         │                     │   │
│  │  ┌─────────────┐  ┌──────────────┐  ┌──┴───────────────┐     │   │
│  │  │ ChatClient  │  │  ChatMemory  │  │   VectorStore    │     │   │
│  │  │ (Gemini)    │  │  (대화 이력) │  │   (pgvector)     │     │   │
│  │  └──────┬──────┘  └──────────────┘  └──────────────────┘     │   │
│  │         │                                                     │   │
│  │  ┌──────┴──────┐  ┌──────────────┐                            │   │
│  │  │  RAG Chat   │  │  Embedding   │  3,657 농업 문서           │   │
│  │  │  Service    │  │  (768차원)   │  cosine 유사도 검색        │   │
│  │  └─────────────┘  └──────────────┘                            │   │
│  └───────────────────────────────────────────────────────────────┘   │
│                                                                      │
│  ┌───────────────────────────────────────────────────────────────┐   │
│  │            Database (Supabase PostgreSQL + pgvector)           │   │
│  │  사용자 | 진단 | 진단결과 | 방제 | 채팅 | 임베딩 | 작물      │   │
│  └───────────────────────────────────────────────────────────────┘   │
│                                                                      │
│  ┌───────────────────┐  ┌───────────────────┐  ┌─────────────────┐  │
│  │  Redis (Upstash)  │  │  GCS (Storage)    │  │  Open-Meteo API │  │
│  │  토큰 관리/캐싱   │  │  진단 이미지 저장 │  │  날씨 조회      │  │
│  └───────────────────┘  └───────────────────┘  └─────────────────┘  │
└──────────┬───────────────────────────────────────────────────────────┘
           │ HTTP (이미지 + 작물명 전송)
           ▼
┌──────────────────────────────────────────────────────────────────────┐
│              AI Diagnosis Server (FastAPI · Cloud Run)                │
│                                                                      │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │               하이브리드 추론 파이프라인                          │ │
│  │                                                                 │ │
│  │  ┌──────────────┐  conf ≥ 0.35  ┌────────────────────────────┐ │ │
│  │  │  YOLO v8     │ ────────────▶ │ 결과 반환 (source: "yolo") │ │ │
│  │  │  10작물      │               └────────────────────────────┘ │ │
│  │  │  19질병+정상 │                                               │ │
│  │  └──────┬───────┘  탐지 실패 / 낮은 conf / 작물 불일치         │ │
│  │         ▼                                                       │ │
│  │  ┌──────────────┐               ┌────────────────────────────┐ │ │
│  │  │ Gemini VLM   │ ────────────▶ │ 결과 반환 (source:"gemini")│ │ │
│  │  │ 2.5-flash    │  zero-shot    │ lowConfidence: true        │ │ │
│  │  │ 제로샷 진단  │               └────────────────────────────┘ │ │
│  │  └──────────────┘                                               │ │
│  └─────────────────────────────────────────────────────────────────┘ │
│                                                                      │
│  심각도: 면적% + 공격성 + 분포 → 규칙 기반 (경미/보통/심각)         │
└──────────────────────────────────────────────────────────────────────┘
```

### 아키텍처 설계 요약

| 구성 요소 | 기술 | 역할 |
|---|---|---|
| **Backend Server** | Spring Boot 4.x + Spring AI 2.0 | REST API, 인증, LLM 연동, RAG 챗봇, 날씨 연동 |
| **AI Diagnosis Server** | FastAPI + YOLO v8 + Gemini VLM | YOLO → Gemini fallback 하이브리드 질병 진단 |
| **LLM** | Google Gemini 2.5 Flash | 챗봇 응답 생성, 텍스트 임베딩, VLM 진단 |
| **Database** | Supabase PostgreSQL + pgvector | 사용자, 진단, 채팅, 벡터 임베딩 저장 |
| **Storage** | Google Cloud Storage | 진단 이미지 저장 |
| **Weather** | Open-Meteo API | 위치 기반 기온/습도/강수량 조회 (무료) |
| **Cache** | Redis (Upstash) | 리프레시 토큰 관리, 캐싱 |
| **Infra** | GCP Cloud Run (2 서비스) | 백엔드 + AI 서버 컨테이너 배포 |
| **Client** | Flutter | 모바일 앱 (Android / iOS) |

---

## 기술 스택

| 분류 | 기술 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 4.x |
| AI Integration | Spring AI 2.0 (Gemini Chat, Embedding, pgvector VectorStore) |
| ORM | Spring Data JPA / Hibernate |
| Database | Supabase PostgreSQL + pgvector (768차원) |
| Migration | Flyway (V1~V7) |
| Cache | Redis (Upstash) |
| Auth | Spring Security + JWT + HttpOnly Cookie |
| Storage | Google Cloud Storage (진단 이미지) |
| Weather | Open-Meteo API (Geocoding + Forecast) |
| Infra | GCP Cloud Run, Docker |
| Build | Gradle |
| Code Style | Spotless (Google Java Format) |
| AI Diagnosis | FastAPI + YOLO v8 + Gemini 2.5 Flash VLM (별도 서버) |

---

## 프로젝트 구조

```
src/
└── main/
    ├── java/com/gdg/sdg/
    │   ├── config/                # Security, Spring AI 등 설정
    │   ├── domain/
    │   │   ├── user/              # 사용자 도메인
    │   │   ├── token/             # RefreshToken 도메인
    │   │   ├── crop/              # 작물 도메인
    │   │   ├── diagnosis/         # 진단 도메인
    │   │   │   ├── client/        #   AI 서버 클라이언트
    │   │   │   ├── controller/
    │   │   │   ├── dto/
    │   │   │   ├── entity/
    │   │   │   ├── repository/
    │   │   │   └── service/       #   DiagnosisService, WeatherService
    │   │   ├── treatment/         # 방제 단계 도메인
    │   │   ├── image/             # GCS 이미지 업로드 도메인
    │   │   ├── chat/              # 채팅 도메인
    │   │   └── embedding/         # RAG 벡터 임베딩 도메인
    │   └── global/                # 예외 처리, 공통 응답, 유틸리티
    └── resources/
        ├── db/migration/          # Flyway 마이그레이션 (V1~V7)
        └── application.yaml
```

---

## 시작하기

### 요구사항

- Java 21+
- Supabase PostgreSQL (pgvector 확장)

### 환경변수 설정

`.env.example`을 복사하여 `.env` 파일을 생성한다.

```bash
cp .env.example .env
```

```bash
SUPABASE_DB_URL=jdbc:postgresql://db.<project-ref>.supabase.co:5432/postgres?sslmode=require
SUPABASE_DB_USERNAME=postgres
SUPABASE_DB_PASSWORD=<database-password>
SUPABASE_DIRECT_URL=jdbc:postgresql://db.<project-ref>.supabase.co:5432/postgres
SUPABASE_DIRECT_USERNAME=postgres
SUPABASE_DIRECT_PASSWORD=<database-password>
JWT_SECRET=<jwt-secret-key>
GOOGLE_GENAI_API_KEY=<gemini-api-key>
AI_DIAGNOSIS_URL=<ai-server-url>
GCS_BUCKET_NAME=<gcs-bucket-name>
```

### 실행

```bash
# 빌드
./gradlew build

# 실행
./gradlew bootRun
```

### 환경별 설정

| 환경 | 프로파일 | DB 연결 | Flyway | 포트 |
|------|---------|---------|--------|------|
| 로컬 개발 | `local` | Supabase (pooler) | 활성화 | 8090 |
| 통합 테스트 | `integration` | Testcontainers (Docker) | 활성화 | - |
| 운영 | `prod` | Supabase (직접 연결) | 활성화 | 8080 |

**로컬 개발** (`application-local.yaml`)
- Flyway 활성화
- 서버 포트 8090 사용
- `.env`에 Supabase pooler 연결 정보 필요

**통합 테스트**
- Docker 필수: Testcontainers가 PostgreSQL 컨테이너(`pgvector/pgvector:pg16`)를 자동 생성
- `@ServiceConnection`이 DB 연결을 Testcontainer로 자동 설정
- Flyway가 V1~V7 마이그레이션을 컨테이너 DB에 실행
- Spring AI AutoConfiguration 제외 (`TestAiConfig`에서 Mock 처리)
- 실행: `./gradlew test`

**운영**
- Docker 멀티스테이지 빌드 (`eclipse-temurin:21`) → Cloud Run 배포
- Supabase 직접 연결 URL 필요 (IPv6 지원 환경)
- 환경변수 `SUPABASE_DIRECT_URL`, `SUPABASE_DIRECT_USERNAME`, `SUPABASE_DIRECT_PASSWORD` 설정
- Flyway가 앱 시작 시 마이그레이션 자동 실행

---

## 문서

| 문서 | 설명 |
|------|------|
| [API 명세서](docs/api/api-spec.md) | 전체 API 엔드포인트 및 Request/Response 명세 |
| [ERD](docs/database/erd.md) | 데이터베이스 테이블 설계 및 관계도 |

---

## Contributing

1. 이슈를 확인하거나 새 이슈를 생성한다.
2. `feat/기능명` 또는 `fix/버그명` 브랜치를 생성한다.
3. [Spotless](https://github.com/diffplug/spotless) 포맷을 적용한다: `./gradlew spotlessApply`
4. PR을 생성하고 리뷰를 요청한다.

---

## 팀원

| 역할 | 이름 | 담당 |
|------|------|------|
| Backend | **정종인** | API 서버 개발, 이미지 업로드 파이프라인, AI 서버 연동 |
| Backend | **정유현** | Weather API 연동, 방제 추천 로직, ERD 설계 |

---

## 개발 현황

- [x] 프로젝트 초기 설정
- [x] Supabase 데이터소스 설정
- [x] Flyway 마이그레이션 (V1~V7 스키마)
- [x] ERD 기반 Entity 구현
- [x] Spotless 코드 포맷팅 설정
- [x] 회원 인증 (JWT + HttpOnly Cookie)
- [x] 이미지 업로드 (GCS) 및 AI 서버 연동
- [x] Open-Meteo 날씨 API 연동
- [x] 한국어 병명 → 영문 키 매핑 (치료법 연결)
- [x] 진단 기록 / 캘린더 API
- [x] RAG 챗봇 API
- [x] Cloud Run 배포 (백엔드 + AI 서버)

---

<div align="center">

<br/>

**AgriGuard · 2026**

*GDG on Campus DGU · SDG Project*

*스마트폰 하나로, 농작물 건강을 지키다*

</div>
