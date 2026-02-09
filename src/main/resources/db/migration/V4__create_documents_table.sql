-- Tabla de documentos subidos por clientes

CREATE TYPE document_type AS ENUM (
    'INE', 
    'PROOF_OF_ADDRESS', 
    'PROOF_OF_INCOME', 
    'TAX_RETURN', 
    'BANK_STATEMENT',
    'EMPLOYMENT_LETTER',
    'CREDIT_BUREAU',
    'PROPERTY_APPRAISAL',
    'PROPERTY_DEED',
    'MARRIAGE_CERTIFICATE',
    'OTHER'
);

CREATE TYPE document_status AS ENUM ('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED');

CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    document_type document_type NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    status document_status NOT NULL DEFAULT 'PENDING',
    upload_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Información de revisión
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    rejection_reason TEXT,
    
    -- Metadata
    expiry_date DATE,
    notes TEXT,
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    
    CONSTRAINT fk_documents_client FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT fk_documents_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users(id),
    CONSTRAINT fk_documents_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_documents_updated_by FOREIGN KEY (updated_by) REFERENCES users(id),
    CONSTRAINT chk_documents_file_size CHECK (file_size > 0)
);

-- Índices
CREATE INDEX idx_documents_client_id ON documents(client_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_documents_type ON documents(document_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_documents_status ON documents(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_documents_upload_date ON documents(upload_date);
CREATE INDEX idx_documents_deleted_at ON documents(deleted_at);

-- Trigger para updated_at
CREATE TRIGGER update_documents_updated_at BEFORE UPDATE ON documents
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios
COMMENT ON TABLE documents IS 'Documentos subidos por clientes para el proceso hipotecario';
COMMENT ON COLUMN documents.file_path IS 'Ruta relativa del archivo en el sistema de almacenamiento';
COMMENT ON COLUMN documents.file_size IS 'Tamaño del archivo en bytes';
COMMENT ON COLUMN documents.status IS 'Estado de validación del documento';
COMMENT ON COLUMN documents.expiry_date IS 'Fecha de expiración del documento (ej: INE)';
