CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    dsn_key VARCHAR(255) UNIQUE NOT NULL,
    platform VARCHAR(50) DEFAULT 'java',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE error_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id UUID REFERENCES applications(id) ON DELETE CASCADE,
    exception_type VARCHAR(500),
    message TEXT,
    stack_trace TEXT,
    level VARCHAR(20) DEFAULT 'ERROR',
    group_hash VARCHAR(64),
    request_url VARCHAR(1000),
    request_method VARCHAR(10),
    heap_memory_mb INTEGER,
    thread_name VARCHAR(255),
    breadcrumbs JSONB,
    server_name VARCHAR(255),
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE error_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id UUID REFERENCES applications(id) ON DELETE CASCADE,
    group_hash VARCHAR(64) UNIQUE NOT NULL,
    exception_type VARCHAR(500),
    message_summary VARCHAR(1000),
    level VARCHAR(20),
    occurrence_count INTEGER DEFAULT 1,
    first_seen TIMESTAMP DEFAULT NOW(),
    last_seen TIMESTAMP DEFAULT NOW(),
    is_resolved BOOLEAN DEFAULT FALSE
);

CREATE INDEX idx_error_events_app_id ON error_events(app_id);
CREATE INDEX idx_error_events_created_at ON error_events(created_at);
CREATE INDEX idx_error_events_level ON error_events(level);
CREATE INDEX idx_error_events_group_hash ON error_events(group_hash);
CREATE INDEX idx_error_groups_app_id ON error_groups(app_id);