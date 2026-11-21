CREATE TABLE prefecture_applications_tb (
    application_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    prefecture_name VARCHAR(150) NOT NULL,
    municipality VARCHAR(120) NOT NULL,
    state VARCHAR(2) NOT NULL,
    ibge_code VARCHAR(10),
    cnpj VARCHAR(18) NOT NULL,
    institutional_email VARCHAR(160) NOT NULL,
    institutional_phone VARCHAR(30) NOT NULL,

    responsible_name VARCHAR(150) NOT NULL,
    responsible_email VARCHAR(160) NOT NULL,
    responsible_phone VARCHAR(30) NOT NULL,
    responsible_cpf VARCHAR(14),

    status VARCHAR(40) NOT NULL,
    privacy_accepted_at TIMESTAMP NOT NULL,
    public_access_token VARCHAR(255) NOT NULL UNIQUE,

    rejection_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP,
    reviewed_id UUID,

    CONSTRAINT prefecture_applications_users FOREIGN KEY (reviewed_id) REFERENCES users_tb(user_id)
);