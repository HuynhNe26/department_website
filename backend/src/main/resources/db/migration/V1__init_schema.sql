CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    avatar_url VARCHAR(255),
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until TIMESTAMPTZ,
    last_login_at TIMESTAMPTZ
);

CREATE TABLE rooms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    code VARCHAR(32) NOT NULL UNIQUE,
    floor_number INTEGER NOT NULL,
    area_square_meters NUMERIC(10,2) NOT NULL,
    monthly_rent NUMERIC(12,2) NOT NULL,
    deposit_amount NUMERIC(12,2) NOT NULL,
    max_occupants INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    note TEXT
);

CREATE TABLE contracts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id),
    room_id UUID NOT NULL REFERENCES rooms(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent NUMERIC(12,2) NOT NULL,
    security_deposit NUMERIC(12,2) NOT NULL,
    benefits TEXT,
    status VARCHAR(32) NOT NULL
);

CREATE TABLE login_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID REFERENCES users(id),
    email VARCHAR(120) NOT NULL,
    successful BOOLEAN NOT NULL,
    ip_address VARCHAR(80),
    user_agent VARCHAR(255),
    failure_reason VARCHAR(255),
    logged_in_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id),
    token_id VARCHAR(120) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    ip_address VARCHAR(80),
    user_agent VARCHAR(255)
);

CREATE TABLE utility_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    room_id UUID NOT NULL REFERENCES rooms(id),
    user_id UUID NOT NULL REFERENCES users(id),
    billing_month DATE NOT NULL,
    electricity_previous NUMERIC(10,2) NOT NULL,
    electricity_current NUMERIC(10,2) NOT NULL,
    electricity_usage NUMERIC(10,2) NOT NULL,
    electricity_unit_price NUMERIC(12,2) NOT NULL,
    electricity_cost NUMERIC(12,2) NOT NULL,
    water_previous NUMERIC(10,2) NOT NULL,
    water_current NUMERIC(10,2) NOT NULL,
    water_usage NUMERIC(10,2) NOT NULL,
    water_unit_price NUMERIC(12,2) NOT NULL,
    water_cost NUMERIC(12,2) NOT NULL,
    total_cost NUMERIC(12,2) NOT NULL,
    electricity_image_url VARCHAR(500),
    electricity_public_id VARCHAR(500),
    water_image_url VARCHAR(500),
    water_public_id VARCHAR(500),
    UNIQUE (user_id, billing_month)
);

CREATE TABLE payment_receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id),
    room_id UUID NOT NULL REFERENCES rooms(id),
    utility_snapshot_id UUID REFERENCES utility_snapshots(id),
    billing_month DATE NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    tenant_receipt_image_url VARCHAR(500),
    admin_confirmation_image_url VARCHAR(500),
    note TEXT,
    confirmed_at TIMESTAMPTZ,
    confirmed_by UUID REFERENCES users(id)
);

CREATE TABLE incident_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id),
    room_id UUID NOT NULL REFERENCES rooms(id),
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    attachment_url VARCHAR(500),
    resolution_note TEXT,
    resolved_at TIMESTAMPTZ,
    handled_by UUID REFERENCES users(id)
);

CREATE TABLE chat_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    tenant_id UUID NOT NULL REFERENCES users(id),
    admin_id UUID REFERENCES users(id),
    topic VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE chat_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    conversation_id UUID NOT NULL REFERENCES chat_conversations(id),
    sender_user_id UUID REFERENCES users(id),
    sender_type VARCHAR(32) NOT NULL,
    message_type VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    attachment_url VARCHAR(500)
);

CREATE TABLE user_habit_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    average_electricity_usage NUMERIC(10,2),
    average_water_usage NUMERIC(10,2),
    preferred_payment_day INTEGER,
    notes TEXT
);

CREATE TABLE ai_chat_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id),
    channel VARCHAR(32) NOT NULL DEFAULT 'WEB',
    last_summary TEXT
);

CREATE TABLE ai_chat_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    session_id UUID NOT NULL REFERENCES ai_chat_sessions(id),
    sender_type VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    embedding VECTOR(384)
);

CREATE TABLE knowledge_chunks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID REFERENCES users(id),
    source_type VARCHAR(64) NOT NULL,
    source_ref VARCHAR(255),
    content TEXT NOT NULL,
    embedding VECTOR(384),
    metadata JSONB DEFAULT '{}'::jsonb
);

CREATE INDEX idx_contract_user_status ON contracts (user_id, status);
CREATE INDEX idx_utility_user_month ON utility_snapshots (user_id, billing_month DESC);
CREATE INDEX idx_payment_user_month ON payment_receipts (user_id, billing_month DESC);
CREATE INDEX idx_incident_user_created ON incident_reports (user_id, created_at DESC);
CREATE INDEX idx_conversation_tenant_updated ON chat_conversations (tenant_id, updated_at DESC);
CREATE INDEX idx_message_conversation_created ON chat_messages (conversation_id, created_at ASC);
