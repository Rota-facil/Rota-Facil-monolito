CREATE TABLE prefecture_application_documents_tb (
    document_id UUID PRIMARY KEY,

    application_id UUID NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    object_key VARCHAR(500) NOT NULL UNIQUE,
    mime_type VARCHAR(100) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    file_category VARCHAR(40) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_application_documents_application
    FOREIGN KEY (application_id) REFERENCES REFERENCES prefecture_applications_tb(application_id) ON DELETE CASCADE
);