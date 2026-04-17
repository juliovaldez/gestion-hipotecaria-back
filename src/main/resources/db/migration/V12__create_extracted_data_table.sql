-- Tabla de datos extraídos de documentos mediante OCR
-- Almacena información estructurada extraída de documentos

CREATE TYPE extraction_type AS ENUM (
    'INE_FRONT',
    'INE_BACK',
    'PROOF_OF_INCOME',
    'BANK_STATEMENT',
    'PROOF_OF_ADDRESS',
    'TAX_RETURN',
    'EMPLOYMENT_LETTER',
    'BIRTH_CERTIFICATE',
    'MARRIAGE_CERTIFICATE',
    'CURP',
    'RFC'
);

CREATE TYPE processing_status AS ENUM ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'PARTIAL', 'VALIDATED');

CREATE TABLE extracted_data (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL,
    client_id BIGINT NOT NULL,
    extraction_type extraction_type NOT NULL,

    -- Datos extraídos en formato JSONB
    -- Estructura: { "fieldName": {"value": "...", "confidence": 0.95, "source": "OCR"} }
    structured_data JSONB NOT NULL DEFAULT '{}',

    -- Puntaje de confianza (0.0 a 1.0)
    confidence_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,

    -- Campos con baja confianza
    low_confidence_fields JSONB,

    -- Discrepancias con el perfil
    -- Estructura: { "fieldName": {"profileValue": "...", "extractedValue": "...", "discrepancyType": "MISMATCH"} }
    discrepancies JSONB,

    processing_status processing_status NOT NULL DEFAULT 'PENDING',
    error_message TEXT,

    -- Número de intento de extracción (para reintentos automáticos)
    extraction_attempt INTEGER NOT NULL DEFAULT 1,

    -- ID del job para tracking
    job_id VARCHAR(100),

    processed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,

    CONSTRAINT fk_extracted_data_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_extracted_data_client FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT chk_extracted_confidence_score CHECK (confidence_score >= 0 AND confidence_score <= 1)
);

-- Índices
CREATE INDEX idx_extracted_data_document_id ON extracted_data(document_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_extracted_data_client_id ON extracted_data(client_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_extracted_data_type ON extracted_data(extraction_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_extracted_data_status ON extracted_data(processing_status) WHERE deleted_at IS NULL;
CREATE INDEX idx_extracted_data_confidence ON extracted_data(confidence_score) WHERE deleted_at IS NULL;
CREATE INDEX idx_extracted_data_job_id ON extracted_data(job_id);
CREATE INDEX idx_extracted_data_deleted_at ON extracted_data(deleted_at);

-- GIN index para búsqueda eficiente en JSONB
CREATE INDEX idx_extracted_data_structured_data_gin ON extracted_data USING GIN (structured_data);
CREATE INDEX idx_extracted_data_discrepancies_gin ON extracted_data USING GIN (discrepancies);

-- Trigger para updated_at
CREATE TRIGGER update_extracted_data_updated_at BEFORE UPDATE ON extracted_data
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios
COMMENT ON TABLE extracted_data IS 'Datos extraídos de documentos mediante OCR y parsing';
COMMENT ON COLUMN extracted_data.structured_data IS 'Datos extraídos en formato estructurado JSONB';
COMMENT ON COLUMN extracted_data.confidence_score IS 'Nivel de confianza de la extracción (0.0 a 1.0)';
COMMENT ON COLUMN extracted_data.discrepancies IS 'Diferencias detectadas con el perfil del cliente';
COMMENT ON COLUMN extracted_data.processing_status IS 'Estado del procesamiento de la extracción';
COMMENT ON COLUMN extracted_data.job_id IS 'ID del job asíncrono para tracking';
