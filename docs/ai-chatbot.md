# Spring AI + Gemini RAG 챗봇 구현

Spring AI 2.0, Google Gemini, pgvector를 활용한 농업 RAG(Retrieval-Augmented Generation) 챗봇의 핵심 구현을 정리한다.

---

## 1. 아키텍처 개요

### 서비스 아키텍처

```
┌──────────────────────────────────────────────────────────────────────────┐
│                       Mobile App (Flutter)                                │
└────────────────────────────────┬─────────────────────────────────────────┘
                                 │ POST /chat/sessions/{id}/messages
                                 ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                        API Layer (ChatController)                         │
└────────────────────────────────┬─────────────────────────────────────────┘
                                 │
                                 ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                     Business Layer (ChatService)                          │
│                                                                          │
│  사용자 메시지 저장 → AiChatService 호출 → AI 응답 저장                  │
│                              │                                           │
│  ┌───────────────────────────┼───────────────────────────────────────┐   │
│  │                   AiChatService (컨텍스트 조합)                    │   │
│  │                                                                   │   │
│  │  ① 진단 컨텍스트 ─────── 작물명 / 병명 / 심각도 / 신뢰도         │   │
│  │                              │                                    │   │
│  │  ② RAG 검색 ─────────── RagService                               │   │
│  │                              │                                    │   │
│  │                     EmbeddingService                              │   │
│  │                      (질문 → float[768])                          │   │
│  │                              │                                    │   │
│  │                     pgvector 코사인 검색                          │   │
│  │                      (embedding <=> ?, top-3)                     │   │
│  │                              │                                    │   │
│  │  ③ 대화 이력 ─────── 최근 20건 (역순 → 시간순)                   │   │
│  │                              │                                    │   │
│  │  ④ 시스템 메시지 조합 ── SYSTEM_PROMPT + ①②③                     │   │
│  │                              │                                    │   │
│  │                     ChatClient (Gemini) 호출 ──────────── ▶ 응답  │   │
│  └──────────────────────────────────────────────────────────────────┘   │
└───────────────────────────┬──────────────────────────────────────────────┘
                            │
          ┌─────────────────┼──────────────────┐
          ▼                 ▼                  ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                  Database (Supabase PostgreSQL + pgvector)                 │
│                                                                          │
│  ┌───────────────┐  ┌──────────────────┐  ┌──────────────────────────┐  │
│  │ chat_messages │  │    diagnoses     │  │   document_embeddings    │  │
│  │ chat_sessions │  │ diagnosis_results│  │   vector(768) IVFFlat   │  │
│  └───────────────┘  └──────────────────┘  └──────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                    External — Google Gemini API                           │
│                                                                          │
│  ┌───────────────────────┐     ┌──────────────────────────────────────┐  │
│  │  Gemini Chat Model    │     │  Gemini Embedding 001 (768차원)     │  │
│  │  (대화 응답 생성)     │     │  (텍스트 → 벡터 변환)               │  │
│  └───────────────────────┘     └──────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────────┘

── 앱 시작 시 문서 로딩 ──────────────────────────────────────────────────

  agricultural-docs.jsonl ──▶ DocumentDataLoader ──▶ DocumentLoadingService
       (3,657건 JSONL)          (멱등성 체크)           │
                                                        ▼
                                                   EmbeddingService
                                                  (Gemini Embedding)
                                                        │
                                                        ▼
                                                document_embeddings
                                                 (pgvector 저장)
```

### 기술 스택

| 컴포넌트 | 기술 | 역할 |
|---|---|---|
| Chat Model | Google Gemini (Spring AI ChatClient) | 대화 응답 생성 |
| Embedding Model | Gemini Embedding 001 | 텍스트 → 768차원 벡터 변환 |
| Vector DB | PostgreSQL + pgvector | 벡터 저장 및 코사인 유사도 검색 |
| Vector Index | IVFFlat (lists=100) | 근사 최근접 이웃 탐색 가속 |
| Framework | Spring Boot + Spring AI 2.0 | 애플리케이션 프레임워크 |
| ORM | JPA/Hibernate | 엔티티 매핑 및 데이터 접근 |
| Migration | Flyway | DB 스키마 버전 관리 |

---

## 2. 문서 임베딩 파이프라인

### JSONL 데이터 구조

`src/main/resources/data/agricultural-docs.jsonl`에 3,657건의 농업 문서가 저장되어 있다.

```json
{
  "content": "감자 검은무늬썩음병의 주요 증상은 ...",
  "sourceUrl": "http://ncpms.rda.go.kr/...",
  "targetName": "검은무늬썩음병",
  "cropName": "감자",
  "targetType": "disease",
  "chunkType": "symptom",
  "sourceName": "국가농작물병해충관리시스템"
}
```

| 필드 | 설명 |
|---|---|
| `content` | 문서 본문 (임베딩 대상) |
| `targetName` | 병해충명 (벡터 검색 시 필터링 키) |
| `cropName` | 작물명 |
| `targetType` | 분류 (disease, pest 등) |
| `chunkType` | 청크 유형 — `symptom`, `condition`, `control`, `field_case` |
| `sourceName` | 출처 — 국가농작물병해충관리시스템(NCPMS), 농촌진흥청 농사로 |
| `sourceUrl` | 원본 URL |

### 멱등성 로딩 전략

`DocumentDataLoader`는 `ApplicationRunner`를 구현하여 앱 시작 시 자동 실행된다. 중복 로딩을 방지하기 위해 DB의 기존 문서 수와 JSONL 파일의 총 라인 수를 비교한다.

```java
long count = documentEmbeddingRepository.count();
if (count >= totalLines) {
    log.info("Document embeddings already loaded ({}). Skipping.", count);
    return;
}
if (count > 0) {
    log.info("Partial load detected ({}/{}). Clearing and reloading.", count, totalLines);
    documentEmbeddingRepository.deleteAll();
}
```

| DB 상태 | 동작 |
|---|---|
| `count >= totalLines` | 로딩 완료 상태 → 스킵 |
| `0 < count < totalLines` | 부분 로딩 감지 → 전체 삭제 후 재로딩 |
| `count == 0` | 초기 상태 → 전체 로딩 |

`@Profile("!test & !integration")`으로 테스트 환경에서는 실행되지 않는다.

### 임베딩 변환 과정

`DocumentLoadingService.loadDocument()`에서 각 문서를 벡터로 변환하여 저장한다.

```java
// 1. Gemini Embedding API로 텍스트 → 768차원 float[] 변환
float[] embedding = embeddingService.embed(content);

// 2. 엔티티 생성
DocumentEmbedding document = DocumentEmbedding.builder()
    .content(content)
    .source(source)
    .targetName(targetName)
    // ... 메타데이터 설정
    .build();

// 3. float[] → pgvector 문자열 "[x,y,z]" 변환 후 저장
document.setEmbeddingFromFloats(embedding);
documentEmbeddingRepository.save(document);
```

`EmbeddingService`는 Spring AI의 `EmbeddingModel`을 래핑한다.

```java
public float[] embed(String text) {
    EmbeddingResponse response = embeddingModel.embedForResponse(List.of(text));
    return response.getResults().get(0).getOutput();
}
```

---

## 3. pgvector 벡터 검색 구현

### 테이블 스키마

Flyway V1 마이그레이션에서 pgvector 확장과 테이블을 생성한다.

```sql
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

IVFFlat 인덱스는 `vector_cosine_ops`를 사용하여 코사인 거리 기반 근사 탐색을 수행한다. `lists = 100`은 3,657건 규모에 적합한 클러스터 수다.

### JPA 매핑

pgvector의 `vector` 타입은 Hibernate에서 직접 지원하지 않으므로, `String`으로 매핑하고 `@ColumnTransformer`로 읽기/쓰기 시 타입 캐스팅을 처리한다.

```java
@ColumnTransformer(read = "embedding::text", write = "?::vector")
@Column(name = "embedding", nullable = false, columnDefinition = "vector(768)")
private String embedding;
```

- **읽기**: `embedding::text` — PostgreSQL vector를 `[0.1,0.2,...]` 형식 문자열로 변환
- **쓰기**: `?::vector` — 문자열을 PostgreSQL vector 타입으로 캐스팅

`VectorUtils`가 Java `float[]`과 pgvector 문자열 간 변환을 담당한다.

```java
// float[] → "[0.1,0.2,0.3]"
public static String toVectorString(float[] floats) {
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < floats.length; i++) {
        if (i > 0) sb.append(',');
        sb.append(floats[i]);
    }
    sb.append(']');
    return sb.toString();
}

// "[0.1,0.2,0.3]" → float[]
public static float[] fromVectorString(String vectorStr) {
    String trimmed = vectorStr.trim();
    if (trimmed.startsWith("[")) trimmed = trimmed.substring(1);
    if (trimmed.endsWith("]")) trimmed = trimmed.substring(0, trimmed.length() - 1);
    String[] parts = trimmed.split(",");
    float[] result = new float[parts.length];
    for (int i = 0; i < parts.length; i++) {
        result[i] = Float.parseFloat(parts[i].trim());
    }
    return result;
}
```

### 네이티브 SQL 코사인 거리 검색

`DocumentEmbeddingRepositoryImpl`에서 pgvector의 `<=>` (코사인 거리) 연산자를 사용한 네이티브 쿼리를 실행한다.

```java
// 진단 모드: targetName으로 필터링하여 해당 병해충 문서만 검색
String sql = "SELECT id::text, content, embedding::text, source, target_name, created_at "
    + "FROM document_embeddings "
    + "WHERE target_name = ? "
    + "ORDER BY embedding <=> CAST(? AS vector) "
    + "LIMIT ?";

// 자유 채팅: 전체 문서 대상 검색
String sql = "SELECT id::text, content, embedding::text, source, target_name, created_at "
    + "FROM document_embeddings "
    + "ORDER BY embedding <=> CAST(? AS vector) "
    + "LIMIT ?";
```

- `embedding <=> CAST(? AS vector)`: 쿼리 벡터와의 코사인 거리를 계산하여 오름차순 정렬
- `LIMIT 3`: 가장 유사한 상위 3개 문서 반환
- `@ColumnTransformer`의 `read`는 JPQL 전용이므로, 네이티브 쿼리에서는 `embedding::text`를 직접 명시

진단 세션에서는 `target_name` 필터로 해당 병해충 관련 문서만 검색하고, 자유 채팅에서는 전체 문서를 대상으로 검색한다.

---

## 4. RAG 컨텍스트 빌딩

### `AiChatService.generateResponse()` 컨텍스트 조합 과정

`AiChatService`는 4단계로 컨텍스트를 조합하여 Gemini에 전달한다.

```
SYSTEM_PROMPT (고정)
  + 진단 정보 (선택)
  + RAG 검색 결과 (top-3)
  + 최근 대화 이력 (20건)
  = 최종 시스템 메시지
```

**1단계 — 진단 정보 (세션에 진단이 연결된 경우)**

```java
if (session.getDiagnosis() != null) {
    List<DiagnosisResult> results =
        diagnosisResultRepository.findByDiagnosisIdOrderByRankAsc(
            session.getDiagnosis().getId());
    // 작물명, 진단 병명, 심각도, 신뢰도 추출
    contextBuilder.append("작물: ").append(session.getDiagnosis().getCrop().getName());
    DiagnosisResult topResult = results.get(0);
    contextBuilder.append("진단 병명: ").append(topResult.getDiseaseNameKr());
    contextBuilder.append("심각도: ").append(topResult.getSeverity());
    contextBuilder.append("신뢰도: ").append(topResult.getConfidence()).append("%");
}
```

**2단계 — RAG 검색 결과**

`RagService`가 사용자 질문을 임베딩하고 코사인 유사도 검색으로 top-3 문서를 반환한다.

```java
// 진단 모드: 해당 병해충명으로 필터링
String ragContext = ragService.retrieveContext(userMessage, topResult.getDiseaseName());
// 자유 채팅: 전체 문서 대상
String ragContext = ragService.retrieveContext(userMessage, null);
```

검색 결과는 출처와 함께 포맷팅된다.

```java
context.append("관련 참고 자료:\n\n");
for (int i = 0; i < similarDocs.size(); i++) {
    DocumentEmbedding doc = similarDocs.get(i);
    context.append(i + 1).append(". ").append(doc.getContent())
           .append("\n(출처: ").append(doc.getSource()).append(")\n\n");
}
```

**3단계 — 최근 대화 이력**

최근 20건의 메시지를 역순(최신순)으로 조회한 뒤, 시간순으로 재정렬하여 자연스러운 대화 맥락을 구성한다.

```java
List<ChatMessage> recentMessages =
    chatMessageRepository.findTop20BySessionIdOrderByCreatedAtDesc(session.getId());
// 역순 순회로 시간순 변환
for (int i = recentMessages.size() - 1; i >= 0; i--) {
    ChatMessage msg = recentMessages.get(i);
    contextBuilder.append(msg.getRole().equals("user") ? "사용자" : "AI")
                  .append(": ").append(msg.getText());
}
```

20건을 사용하는 이유는 Gemini의 컨텍스트 윈도우 내에서 충분한 대화 맥락을 제공하면서도 토큰 사용량을 제어하기 위함이다. 사용자/AI 메시지 쌍으로 환산하면 약 10턴의 대화를 유지한다.

**4단계 — 최종 시스템 메시지 조합 및 호출**

```java
String systemMessage = contextBuilder.length() > 0
    ? SYSTEM_PROMPT + "\n\n" + contextBuilder
    : SYSTEM_PROMPT;

String response = chatClient.prompt()
    .system(systemMessage)
    .user(userMessage)
    .call()
    .content();
```

### 최종 시스템 메시지 구성 예시

```
당신은 10년 이상 경력의 농업 기술 지도사 역할을 하는 AI 어시스턴트입니다.
...
(SYSTEM_PROMPT 전문)
...

진단 정보:
작물: 감자
진단 병명: 검은무늬썩음병 (Black Scurf)
심각도: HIGH
신뢰도: 87%

관련 참고 자료:

1. 감자 검은무늬썩음병의 주요 증상은 줄기에서는 부정형의 궤양증상으로 ...
(출처: http://ncpms.rda.go.kr/...)

2. 감자 검은무늬썩음병의 방제 및 관리 방법은 저항성 품종과 ...
(출처: http://ncpms.rda.go.kr/...)

3. 감자 검은무늬썩음병의 발생 환경은 ...
(출처: http://ncpms.rda.go.kr/...)

최근 대화:
사용자: 감자 잎에 갈색 반점이 생겼어요
AI: 사진 진단 결과 검은무늬썩음병으로 확인되었습니다. ...
사용자: 어떻게 치료하나요?
```

### 에러 처리

Spring AI의 예외를 세분화하여 처리한다.

```java
catch (TransientAiException e) {      // 일시적 장애 (네트워크, 속도 제한)
    throw new ServiceException(ErrorCode.AI_SERVICE_UNAVAILABLE);   // 503
} catch (NonTransientAiException e) {  // 영구적 오류 (잘못된 요청, 인증 실패)
    throw new ServiceException(ErrorCode.AI_REQUEST_INVALID);       // 500
} catch (Exception e) {                // 기타 예외
    throw new ServiceException(ErrorCode.AI_RESPONSE_FAILED);      // 500
}
```

| Spring AI 예외 | ErrorCode | HTTP | 의미 |
|---|---|---|---|
| `TransientAiException` | `AI_SERVICE_UNAVAILABLE` | 503 | 재시도 가능한 일시적 장애 |
| `NonTransientAiException` | `AI_REQUEST_INVALID` | 500 | 재시도 불가능한 요청 오류 |
| `Exception` | `AI_RESPONSE_FAILED` | 500 | 기타 예상치 못한 오류 |
