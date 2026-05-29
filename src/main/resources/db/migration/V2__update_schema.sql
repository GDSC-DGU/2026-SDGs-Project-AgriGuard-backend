-- ============================================================
-- V2: ERD 변경사항 반영
-- ============================================================

-- ============================================================
-- 1. crops 마스터 테이블 생성 + 초기 데이터
-- ============================================================
CREATE TABLE crops (
    id         SERIAL PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

INSERT INTO crops (name) VALUES
    ('고추'), ('토마토'), ('딸기'), ('오이'), ('감자'),
    ('배추'), ('상추'), ('파프리카'), ('가지'), ('수박');

-- ============================================================
-- 2. diagnoses: crop_name → crop_id FK 전환
-- ============================================================
ALTER TABLE diagnoses ADD COLUMN crop_id INTEGER;

-- 기존 crop_name 데이터를 crop_id로 이관
UPDATE diagnoses d
SET crop_id = c.id
FROM crops c
WHERE d.crop_name = c.name;

-- crop_name에 해당하는 crop이 없는 경우, crops에 추가 후 매핑
INSERT INTO crops (name)
SELECT DISTINCT crop_name
FROM diagnoses
WHERE crop_name IS NOT NULL
  AND crop_name NOT IN (SELECT name FROM crops);

UPDATE diagnoses d
SET crop_id = c.id
FROM crops c
WHERE d.crop_name = c.name
  AND d.crop_id IS NULL;

-- crop_id NOT NULL 제약 + FK 설정
ALTER TABLE diagnoses ALTER COLUMN crop_id SET NOT NULL;
ALTER TABLE diagnoses ADD CONSTRAINT fk_diagnoses_crop_id
    FOREIGN KEY (crop_id) REFERENCES crops(id);

-- crop_name 컬럼 삭제
ALTER TABLE diagnoses DROP COLUMN crop_name;

-- crop_id 인덱스
CREATE INDEX idx_diagnoses_crop_id ON diagnoses(crop_id);

-- ============================================================
-- 3. diagnoses: 기상 스냅샷 컬럼 추가
-- ============================================================
ALTER TABLE diagnoses ADD COLUMN temperature NUMERIC(4,1);
ALTER TABLE diagnoses ADD COLUMN humidity INTEGER;
ALTER TABLE diagnoses ADD COLUMN precipitation NUMERIC(5,1);

-- ============================================================
-- 4. diagnosis_results: description, source 컬럼 추가
-- ============================================================
ALTER TABLE diagnosis_results ADD COLUMN description TEXT;
ALTER TABLE diagnosis_results ADD COLUMN source VARCHAR(255);

-- ============================================================
-- 5. users: 알림 설정 컬럼 추가
-- ============================================================
ALTER TABLE users ADD COLUMN notify_diagnosis_result BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE users ADD COLUMN notify_treatment_reminder BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE users ADD COLUMN notify_weather_alert BOOLEAN NOT NULL DEFAULT false;

-- ============================================================
-- 6. chat_messages: content → text 컬럼명 변경
-- ============================================================
ALTER TABLE chat_messages RENAME COLUMN content TO text;
