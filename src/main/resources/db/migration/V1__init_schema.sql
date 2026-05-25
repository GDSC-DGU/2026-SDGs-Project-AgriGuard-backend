-- ============================================================
-- pgvector extension (Supabase에서 기본 제공)
-- ============================================================
CREATE EXTENSION IF NOT EXISTS vector;

-- ============================================================
-- 1. users
-- ============================================================
CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name          VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    location      VARCHAR(100),
    farm_type     VARCHAR(50),
    created_at    TIMESTAMP NOT NULL DEFAULT now(),
    updated_at    TIMESTAMP NOT NULL DEFAULT now()
);

-- ============================================================
-- 2. refresh_tokens
-- ============================================================
CREATE TABLE refresh_tokens (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token      VARCHAR(512) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token   ON refresh_tokens(token);

-- ============================================================
-- 3. diagnoses
-- ============================================================
CREATE TABLE diagnoses (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    crop_name        VARCHAR(100) NOT NULL,
    image_url        TEXT NOT NULL,
    location         VARCHAR(100),
    primary_severity VARCHAR(20) NOT NULL,
    treatment_status VARCHAR(20) NOT NULL DEFAULT '방제 필요',
    diagnosed_at     TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_diagnoses_user_id      ON diagnoses(user_id);
CREATE INDEX idx_diagnoses_diagnosed_at ON diagnoses(diagnosed_at);

-- ============================================================
-- 4. diagnosis_results
-- ============================================================
CREATE TABLE diagnosis_results (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    diagnosis_id    UUID NOT NULL REFERENCES diagnoses(id) ON DELETE CASCADE,
    disease_name    VARCHAR(100) NOT NULL,
    disease_name_kr VARCHAR(100) NOT NULL,
    confidence      NUMERIC(5,2) NOT NULL,
    severity        VARCHAR(20) NOT NULL,
    lesion_x        NUMERIC(5,2),
    lesion_y        NUMERIC(5,2),
    lesion_w        NUMERIC(5,2),
    lesion_h        NUMERIC(5,2),
    rank            INTEGER NOT NULL DEFAULT 1
);

CREATE INDEX idx_diagnosis_results_diagnosis_id ON diagnosis_results(diagnosis_id);

-- ============================================================
-- 5. treatment_steps
-- ============================================================
CREATE TABLE treatment_steps (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    disease_name VARCHAR(100) NOT NULL,
    step_order   INTEGER NOT NULL,
    title        VARCHAR(255) NOT NULL,
    description  TEXT NOT NULL,
    chemical     VARCHAR(255),
    created_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_treatment_steps_disease ON treatment_steps(disease_name);

-- ============================================================
-- 6. weather_data
-- ============================================================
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
CREATE INDEX        idx_weather_expires_at ON weather_data(expires_at);

-- ============================================================
-- 7. chat_sessions
-- ============================================================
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

-- ============================================================
-- 8. chat_messages
-- ============================================================
CREATE TABLE chat_messages (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES chat_sessions(id) ON DELETE CASCADE,
    role       VARCHAR(10) NOT NULL,
    content    TEXT NOT NULL,
    verified   BOOLEAN DEFAULT false,
    source     VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_chat_messages_session_id ON chat_messages(session_id);

-- ============================================================
-- 9. document_embeddings (pgvector — ivfflat cosine index)
-- ============================================================
CREATE TABLE document_embeddings (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content      TEXT NOT NULL,
    embedding    vector(768) NOT NULL,
    source       VARCHAR(100),
    disease_name VARCHAR(100),
    created_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX ON document_embeddings
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);
