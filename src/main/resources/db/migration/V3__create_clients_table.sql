-- Tabla de información de Clientes

CREATE TYPE marital_status AS ENUM ('SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED', 'COMMON_LAW');
CREATE TYPE employment_type AS ENUM ('EMPLOYEE', 'SELF_EMPLOYED', 'BUSINESS_OWNER', 'RETIRED', 'UNEMPLOYED');
CREATE TYPE client_stage AS ENUM ('FIRST_CALL', 'PROFILE_COMPLETE', 'DOCUMENTS_PENDING', 'DOCUMENTS_COMPLETE', 'SUBMITTED', 'APPROVED', 'REJECTED');

CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    broker_id BIGINT NOT NULL,
    
    -- Información personal
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    second_last_name VARCHAR(100),
    date_of_birth DATE NOT NULL,
    curp VARCHAR(18) NOT NULL UNIQUE,
    rfc VARCHAR(13) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    mobile_phone VARCHAR(20),
    marital_status marital_status NOT NULL,
    
    -- Dirección actual
    current_address TEXT NOT NULL,
    current_city VARCHAR(100) NOT NULL,
    current_state VARCHAR(100) NOT NULL,
    current_postal_code VARCHAR(10) NOT NULL,
    years_at_current_address INTEGER,
    
    -- Información laboral
    employment_type employment_type NOT NULL,
    employer_name VARCHAR(255),
    job_title VARCHAR(100),
    years_employed INTEGER,
    monthly_income DECIMAL(15,2) NOT NULL,
    additional_income DECIMAL(15,2) DEFAULT 0.00,
    
    -- Información crediticia
    has_existing_mortgage BOOLEAN DEFAULT FALSE,
    existing_mortgage_balance DECIMAL(15,2),
    has_car_loan BOOLEAN DEFAULT FALSE,
    car_loan_balance DECIMAL(15,2),
    has_credit_cards BOOLEAN DEFAULT FALSE,
    credit_card_debt DECIMAL(15,2),
    other_debts DECIMAL(15,2) DEFAULT 0.00,
    
    -- Información de la propiedad deseada
    desired_property_value DECIMAL(15,2),
    desired_loan_amount DECIMAL(15,2),
    down_payment_amount DECIMAL(15,2),
    desired_loan_term_years INTEGER,
    property_type VARCHAR(50),
    property_use VARCHAR(50),
    
    -- Estado del proceso
    stage client_stage NOT NULL DEFAULT 'FIRST_CALL',
    stage_updated_at TIMESTAMP,
    
    -- Notas y observaciones
    notes TEXT,
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    
    CONSTRAINT fk_clients_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_clients_broker FOREIGN KEY (broker_id) REFERENCES brokers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_clients_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_clients_updated_by FOREIGN KEY (updated_by) REFERENCES users(id),
    CONSTRAINT chk_clients_monthly_income CHECK (monthly_income >= 0),
    CONSTRAINT chk_clients_date_of_birth CHECK (date_of_birth < CURRENT_DATE)
);

-- Índices
CREATE INDEX idx_clients_user_id ON clients(user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_clients_broker_id ON clients(broker_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_clients_curp ON clients(curp) WHERE deleted_at IS NULL;
CREATE INDEX idx_clients_rfc ON clients(rfc) WHERE deleted_at IS NULL;
CREATE INDEX idx_clients_stage ON clients(stage) WHERE deleted_at IS NULL;
CREATE INDEX idx_clients_deleted_at ON clients(deleted_at);

-- Trigger para updated_at
CREATE TRIGGER update_clients_updated_at BEFORE UPDATE ON clients
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Trigger para actualizar stage_updated_at cuando cambia el stage
CREATE OR REPLACE FUNCTION update_client_stage_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.stage IS DISTINCT FROM OLD.stage THEN
        NEW.stage_updated_at = CURRENT_TIMESTAMP;
    END IF;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_clients_stage_timestamp BEFORE UPDATE ON clients
    FOR EACH ROW EXECUTE FUNCTION update_client_stage_timestamp();

-- Comentarios
COMMENT ON TABLE clients IS 'Información completa de clientes que solicitan crédito hipotecario';
COMMENT ON COLUMN clients.stage IS 'Etapa actual del cliente en el proceso de solicitud';
COMMENT ON COLUMN clients.curp IS 'CURP del cliente (18 caracteres)';
COMMENT ON COLUMN clients.rfc IS 'RFC del cliente (13 caracteres con homoclave)';
COMMENT ON COLUMN clients.monthly_income IS 'Ingreso mensual bruto del cliente';
COMMENT ON COLUMN clients.additional_income IS 'Ingresos adicionales (rentas, inversiones, etc.)';
