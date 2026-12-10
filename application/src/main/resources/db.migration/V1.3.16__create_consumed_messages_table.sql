CREATE TABLE consumed_messages_tb (
    event_id UUID NOT NULL,
    consumer_queue VARCHAR(180) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id, consumer_queue)
);
