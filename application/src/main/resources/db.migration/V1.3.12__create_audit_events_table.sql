CREATE TABLE IF NOT EXISTS audit_events (
    id UUID PRIMARY KEY,
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    action VARCHAR(80) NOT NULL,
    resource_type VARCHAR(50) NOT NULL,
    resource_id UUID NOT NULL,
    actor_id UUID,
    actor_name VARCHAR(120),
    actor_email VARCHAR(120),
    actor_role VARCHAR(30),
    prefecture_id UUID,
    successful BOOLEAN NOT NULL DEFAULT TRUE,
    description VARCHAR(500) NOT NULL,
    before_data JSONB,
    after_data JSONB,
    changed_fields JSONB
);

CREATE INDEX IF NOT EXISTS idx_audit_events_prefecture_occurred_at
    ON audit_events (prefecture_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_events_resource
    ON audit_events (resource_type, resource_id);

CREATE INDEX IF NOT EXISTS idx_audit_events_actor
    ON audit_events (actor_id, occurred_at DESC);
