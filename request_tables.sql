CREATE TABLE IF NOT EXISTS statuses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL
);

CREATE TABLE IF NOT EXISTS loan_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    min_amount INTEGER NOT NULL,
    max_amount INTEGER NOT NULL,
    interest_rate DOUBLE PRECISION NOT NULL,
    auto_validation BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS applications (
    id BIGSERIAL PRIMARY KEY,
    amount INTEGER NOT NULL,
    term_in_months INTEGER NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    id_loan_type BIGINT NOT NULL,
    id_status BIGINT NOT NULL,
	id_user BIGINT NOT NULL,

    -- Llave foránea a loan_types
    CONSTRAINT fk_application_loan_type
        FOREIGN KEY (id_loan_type)
        REFERENCES loan_types(id)
        ON DELETE RESTRICT,

    -- Llave foránea a statuses
    CONSTRAINT fk_application_status
        FOREIGN KEY (id_status)
        REFERENCES statuses(id)
        ON DELETE RESTRICT
);