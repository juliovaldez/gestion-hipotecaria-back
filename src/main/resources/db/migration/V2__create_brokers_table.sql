-- Tabla de información específica de Brokers

CREATE TABLE brokers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    company_name VARCHAR(255),
    rfc VARCHAR(13) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    mobile_phone VARCHAR(20),
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(10),
    license_number VARCHAR(100),
    license_expiry_date DATE,
    commission_rate DECIMAL(5,2) DEFAULT 0.00,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    CONSTRAINT fk_brokers_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_brokers_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_brokers_updated_by FOREIGN KEY (updated_by) REFERENCES users(id),
    CONSTRAINT chk_brokers_commission_rate CHECK (commission_rate >= 0 AND commission_rate <= 100)
);

-- Índices
CREATE INDEX idx_brokers_user_id ON brokers(user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_brokers_rfc ON brokers(rfc) WHERE deleted_at IS NULL;
CREATE INDEX idx_brokers_deleted_at ON brokers(deleted_at);

-- Trigger para updated_at
CREATE TRIGGER update_brokers_updated_at BEFORE UPDATE ON brokers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios
COMMENT ON TABLE brokers IS 'Información específica de Brokers (asesores hipotecarios)';
COMMENT ON COLUMN brokers.rfc IS 'RFC del broker (13 caracteres con homoclave)';
COMMENT ON COLUMN brokers.commission_rate IS 'Porcentaje de comisión del broker (0-100)';
COMMENT ON COLUMN brokers.license_number IS 'Número de licencia o cédula profesional';
