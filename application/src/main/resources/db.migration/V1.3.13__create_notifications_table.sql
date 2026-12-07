CREATE TABLE IF NOT EXISTS notifications_tb (
    notification_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_id UUID NOT NULL,
    recipient_type VARCHAR(40) NOT NULL,
    notification_type VARCHAR(60) NOT NULL,
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    target_type VARCHAR(40) NOT NULL,
    target_id UUID NOT NULL,
    priority VARCHAR(10) NOT NULL,
    read_ BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_created
    ON notifications_tb (recipient_id, created_at DESC);
