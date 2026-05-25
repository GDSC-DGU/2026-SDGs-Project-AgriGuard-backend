<div align="center">

<br/>

```
██╗      ██████╗ ██╗    ██╗      ██████╗ ██████╗ ███████╗████████╗     █████╗ ██╗
██║     ██╔═══██╗██║    ██║     ██╔════╝██╔═══██╗██╔════╝╚══██╔══╝    ██╔══██╗██║
██║     ██║   ██║██║ █╗ ██║     ██║     ██║   ██║███████╗   ██║       ███████║██║
██║     ██║   ██║██║███╗██║     ██║     ██║   ██║╚════██║   ██║       ██╔══██║██║
███████╗╚██████╔╝╚███╔███╔╝     ╚██████╗╚██████╔╝███████║   ██║       ██║  ██║██║
╚══════╝ ╚═════╝  ╚══╝╚══╝       ╚═════╝ ╚═════╝ ╚══════╝   ╚═╝       ╚═╝  ╚═╝╚═╝
```

### 🌿 Low-cost AI Farm Assistant — Backend Server

**스마트폰 하나로 작물 질병을 진단하고, 방제 시점을 예측하는 저비용 AI 농업 플랫폼**

<br/>

![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL-3ECF8E?style=flat-square&logo=supabase&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square&logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=flat-square&logo=docker&logoColor=white)
![FastAPI](https://img.shields.io/badge/AI_Server-FastAPI-009688?style=flat-square&logo=fastapi&logoColor=white)

<br/>

</div>

---

## 📌 프로젝트 개요

현재 스마트팜 기술은 **높은 초기 구축 비용**, **기술 접근성 한계**, **질병 대응 의사결정의 어려움** 등으로 소규모 농가에서 활용이 제한된다.

**Low-cost AI Farm Assistant**는 이 문제를 해결하기 위해

> 스마트폰 이미지 + 공개 기상 데이터 + AI 진단 이력

을 결합하여, 스마트팜 설비 없이도 정밀 농업 의사결정을 지원하는 플랫폼이다.

본 레포지토리는 해당 서비스의 **Spring Boot 기반 백엔드 서버**다.

---

## 🏗️ 시스템 아키텍처

```
┌─────────────────────────────────────────────────────────────────┐
│                        Mobile App (Flutter)                     │
└──────────────────────────────┬──────────────────────────────────┘
                               │ REST API
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Backend Server (Spring Boot)                  │
│                                                                  │
│  ┌─────────────────┐   ┌──────────────────┐   ┌─────────────┐  │
│  │  Image Upload   │   │  Weather Service  │   │  Auth / JWT │  │
│  │  & Processing   │   │  (Location-based) │   │   Module    │  │
│  └────────┬────────┘   └────────┬─────────┘   └─────────────┘  │
│           │                     │                                │
│  ┌────────▼────────┐   ┌────────▼─────────┐   ┌─────────────┐  │
│  │  AI Server      │   │  Risk Analysis    │   │  Dashboard  │  │
│  │  연동 (FastAPI) │   │  Service          │   │  Service    │  │
│  └────────┬────────┘   └────────┬─────────┘   └──────┬──────┘  │
│           │                     │                     │         │
│  ┌────────▼─────────────────────▼─────────────────────▼──────┐ │
│  │                Database (Supabase PostgreSQL)                │ │
│  │   사용자 | 진단 기록 | 감염 정도 | 위험도 | 방제 이력       │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                    AI Analysis Server (FastAPI)                  │
│                                                                  │
│   Leaf Segmentation  →  Disease Segmentation  →  Classification │
│                                    ↓                            │
│                           Severity Estimation                   │
│          (SAM2 · DINOv2 · XGBoost · PlantVillage Dataset)       │
└─────────────────────────────────────────────────────────────────┘
```

---

## ⚙️ 주요 기능

### 🔬 1. 작물 질병 분석 연동
AI 서버(FastAPI)와 통신하여 업로드된 작물 잎 이미지를 분석한다.

- 잎 영역 Segmentation
- 병변 영역 Segmentation
- 질병 종류 분류
- 감염 면적 비율 기반 Severity 추정 (`0~10%` 경미 / `10~30%` 보통 / `30%+` 심각)

### 🌦️ 2. 위치 기반 기상 데이터 수집
사용자의 위치 정보를 기반으로 Weather API를 호출하여 실시간 환경 데이터를 수집한다.

- 온도 / 습도 / 강수량 수집 및 정제
- 질병별 환경 위험 조건 매핑

### 📊 3. 개인 맞춤 위험도 계산
진단 결과 + 기상 데이터 + 사용자 진단 이력을 종합하여 위험도를 산출한다.

- 현재 감염 정도 반영
- 과거 진단 이력 가중치 적용
- 정기 배치를 통한 위험도 재계산 및 상태 업데이트

### 📅 4. 방제 시점 추천
위험도 분석 결과를 바탕으로 방제 우선순위와 대응 가이드를 제공한다.

- `24~48시간 내 방제 권장` 등 구체적 시점 안내
- 고온다습 환경에서의 확산 가능성 경보
- 즉시 제거가 필요한 병변 알림

### 📈 5. 대시보드용 데이터 제공
사용자 작물 관리 현황을 프론트엔드에 전달한다.

- 날짜별 위험도 변화 추이
- 감염 정도 변화 기록
- 방제 이력 및 추천 기록 조회

---

## 🗄️ 데이터베이스 구조

```
users                    diagnosis_records
├── id (PK)              ├── id (PK)
├── username             ├── user_id (FK)
├── email                ├── image_url
├── location_lat         ├── disease_type
├── location_lng         ├── severity (%)
└── created_at           ├── diagnosed_at
                         └── image_result_url

risk_analysis            treatment_history
├── id (PK)              ├── id (PK)
├── diagnosis_id (FK)    ├── user_id (FK)
├── risk_score           ├── diagnosis_id (FK)
├── weather_temp         ├── treatment_type
├── weather_humidity     ├── treated_at
├── weather_rainfall     └── notes
└── analyzed_at
```

---

## 🛠️ 기술 스택

| 분류 | 기술 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 4.x |
| ORM | Spring Data JPA / Hibernate |
| Database | Supabase PostgreSQL |
| Cache | Redis |
| Auth | Spring Security + JWT |
| API Communication | RestTemplate / WebClient (AI Server) |
| Build | Gradle |
| Container | Docker / Docker Compose |
| External API | Weather API (OpenWeatherMap 등) |

---

## 📂 프로젝트 구조

```
src/
└── main/
    ├── java/com/lowcost/farmassistant/
    │   ├── domain/
    │   │   ├── user/            # 사용자 도메인
    │   │   ├── diagnosis/       # 진단 기록 도메인
    │   │   ├── risk/            # 위험도 분석 도메인
    │   │   └── treatment/       # 방제 이력 도메인
    │   ├── global/
    │   │   ├── config/          # Security, Redis, Async 설정
    │   │   ├── exception/       # 글로벌 예외 처리
    │   │   └── response/        # 공통 응답 형식
    │   ├── infra/
    │   │   ├── ai/              # AI 서버 연동 클라이언트
    │   │   └── weather/         # Weather API 클라이언트
    │   └── batch/               # 위험도 재계산 배치
    └── resources/
        └── application.yml
```

---

## 🚀 시작하기

### 요구사항

- Java 21+
- Supabase PostgreSQL
- Redis
- Docker (선택)

### 환경변수 설정

```bash
SUPABASE_DB_URL=jdbc:postgresql://db.<project-ref>.supabase.co:5432/postgres?sslmode=require
SUPABASE_DB_USERNAME=postgres
SUPABASE_DB_PASSWORD=<database-password>
AI_SERVER_URL=<fastapi-server-url>
WEATHER_API_KEY=<weather-api-key>
JWT_SECRET=<jwt-secret>
```

### 실행

```bash
# 의존성 설치 및 빌드
./gradlew build

# 실행
./gradlew bootRun

# Docker Compose로 실행
docker-compose up -d
```

---

## 📡 API 명세

| Method | Endpoint | 설명 |
|--------|----------|------|
| `POST` | `/api/auth/signup` | 회원가입 |
| `POST` | `/api/auth/login` | 로그인 |
| `POST` | `/api/diagnosis` | 작물 이미지 업로드 및 진단 요청 |
| `GET` | `/api/diagnosis/{id}` | 진단 결과 조회 |
| `GET` | `/api/diagnosis/history` | 진단 이력 목록 조회 |
| `GET` | `/api/risk/current` | 현재 위험도 조회 |
| `GET` | `/api/dashboard` | 대시보드 데이터 조회 |
| `GET` | `/api/treatment/history` | 방제 이력 조회 |
| `POST` | `/api/treatment` | 방제 기록 등록 |

---

## 👥 팀원

| 역할 | 이름 | 담당 |
|------|------|------|
| Backend | **정종인** | API 서버 개발, 이미지 업로드 파이프라인, AI 서버 연동, 위험도 계산 서비스 |
| Backend | **정유현** | Weather API 연동, 방제 추천 로직, 대시보드 데이터 가공, 배치 처리, 캐싱 최적화 |

---

## 📋 개발 현황

- [x] 프로젝트 초기 설정
- [ ] 회원 인증 (JWT)
- [ ] 이미지 업로드 및 AI 서버 연동
- [ ] Weather API 연동
- [ ] 위험도 계산 서비스
- [ ] 방제 시점 추천 로직
- [ ] 대시보드 API
- [ ] 배치 기반 위험도 재계산
- [ ] Redis 캐싱 적용
- [ ] Docker 배포

---

<div align="center">

<br/>

**SDG PROJECT · 2025**

*스마트팜 없이도, 스마트하게 농사짓다*

</div>
