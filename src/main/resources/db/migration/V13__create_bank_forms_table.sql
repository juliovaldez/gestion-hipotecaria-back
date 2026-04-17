-- Tabla de formatos bancarios generados
-- Contiene metadatos de formatos bancarios llenados para clientes

CREATE TYPE bank_code AS ENUM (
    'HSBC',
    'SANTANDER',
    'SCOTIABANK',
    'BANORTE',
    'BANAMEX',
    'BANREGIO'
);

CREATE TYPE form_status AS ENUM ('GENERATING', 'GENERATED', 'VALIDATED', 'REJECTED', 'OUTDATED', 'GENERATION_FAILED');

CREATE TABLE bank_forms (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    bank_code bank_code NOT NULL,

    -- Tipo de formato (ej: HSBC_CREDITO_HIPOTECARIO, SANTANDER_SOLICITUD_DIGITAL)
    form_type VARCHAR(100) NOT NULL,

    form_name VARCHAR(255) NOT NULL,

    -- Información del archivo generado
    file_name VARCHAR(500),
    file_path VARCHAR(500),
    file_url VARCHAR(1000),
    file_size BIGINT,
    mime_type VARCHAR(100),

    -- Mapeo de campos en formato JSONB
    -- Estructura: { "fieldName": {"value": "...", "source": "PROFILE|DOCUMENT|DEFAULT", "confidence": 1.0 } }
    field_mapping JSONB,

    -- Estadísticas de completitud
    completion_percentage INTEGER NOT NULL DEFAULT 0,
    total_fields INTEGER NOT NULL DEFAULT 0,
    filled_fields INTEGER NOT NULL DEFAULT 0,
    missing_fields INTEGER NOT NULL DEFAULT 0,

    -- Metadatos adicionales
    metadata JSONB,

    form_status form_status NOT NULL DEFAULT 'GENERATING',

    -- Validación del formato
    validated_by BIGINT,
    validated_at TIMESTAMP,
    validation_notes TEXT,

    -- Versionado
    version INTEGER NOT NULL DEFAULT 1,
    is_outdated BOOLEAN NOT NULL DEFAULT FALSE,

    -- Tracking de generación
    generation_job_id VARCHAR(100),
    generated_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,

    CONSTRAINT fk_bank_forms_client FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT fk_bank_forms_validated_by FOREIGN KEY (validated_by) REFERENCES users(id),
    CONSTRAINT chk_bank_forms_completion CHECK (completion_percentage >= 0 AND completion_percentage <= 100),
    CONSTRAINT chk_bank_forms_version CHECK (version >= 1)
);

-- Índices
CREATE INDEX idx_bank_forms_client_id ON bank_forms(client_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_bank_forms_bank_code ON bank_forms(bank_code) WHERE deleted_at IS NULL;
CREATE INDEX idx_bank_forms_form_type ON bank_forms(form_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_bank_forms_status ON bank_forms(form_status) WHERE deleted_at IS NULL;
CREATE INDEX idx_bank_forms_is_outdated ON bank_forms(is_outdated) WHERE deleted_at IS NULL AND is_outdated = TRUE;
CREATE INDEX idx_bank_forms_generation_job_id ON bank_forms(generation_job_id);
CREATE INDEX idx_bank_forms_deleted_at ON bank_forms(deleted_at);

-- GIN index para búsqueda eficiente en JSONB
CREATE INDEX idx_bank_forms_field_mapping_gin ON bank_forms USING GIN (field_mapping);
CREATE INDEX idx_bank_forms_metadata_gin ON bank_forms USING GIN (metadata);

-- Trigger para updated_at
CREATE TRIGGER update_bank_forms_updated_at BEFORE UPDATE ON bank_forms
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios
COMMENT ON TABLE bank_forms IS 'Formatos bancarios generados para clientes';
COMMENT ON COLUMN bank_forms.field_mapping IS 'Mapeo de campos del formato con sus valores y fuentes';
COMMENT ON COLUMN bank_forms.completion_percentage IS 'Porcentaje de completitud del formato (0-100)';
COMMENT ON COLUMN bank_forms.form_status IS 'Estado del formato bancario';
COMMENT ON COLUMN bank_forms.is_outdated IS 'Indica si el formato está desactualizado por cambios en datos';
COMMENT ON COLUMN bank_forms.version IS 'Versión del formato (para regeneraciones)';
