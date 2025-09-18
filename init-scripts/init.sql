-- Conectar a la base de datos request
\c request;

-- Crear extensiones necesarias
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Crear tabla statuses
CREATE TABLE IF NOT EXISTS statuses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL
);

-- Crear tabla loan_types
CREATE TABLE IF NOT EXISTS loan_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    min_amount INTEGER NOT NULL,
    max_amount INTEGER NOT NULL,
    interest_rate DOUBLE PRECISION NOT NULL,
    auto_validation BOOLEAN DEFAULT FALSE
);

-- Crear tabla applications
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

-- Índices para las FK
CREATE INDEX IF NOT EXISTS idx_applications_loan_type_id ON applications (id_loan_type);
CREATE INDEX IF NOT EXISTS idx_applications_status_id ON applications (id_status);
CREATE INDEX IF NOT EXISTS idx_applications_user_id ON applications (id_user);

-- Insertar datos de prueba
INSERT INTO statuses (id, name, description) VALUES
(1, 'PENDIENTE_REVISION', 'Estado inicial de la solicitud'),
(2, 'RECHAZADA', 'Solicitud rechazada'),
(3, 'REVISION_MANUAL', 'Solicitud en revision'),
(4, 'APROBADA', 'Solicitud aprobada')
ON CONFLICT (id) DO NOTHING;

-- Insertar algunos tipos de préstamo de ejemplo
INSERT INTO loan_types (id, name, min_amount, max_amount, interest_rate, auto_validation) VALUES
(1, 'Préstamo Personal', 1000, 50000, 15.5, false),
(2, 'Préstamo de Vehículo', 5000, 100000, 12.0, false),
(3, 'Préstamo de Vivienda', 20000, 500000, 8.5, false),
(4, 'Microcrédito', 100, 5000, 18.0, true)
ON CONFLICT (id) DO NOTHING;

-- Reset las secuencias
SELECT setval('statuses_id_seq', 4, true);
SELECT setval('loan_types_id_seq', 4, true);