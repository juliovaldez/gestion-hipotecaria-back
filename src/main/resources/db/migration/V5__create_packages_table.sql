-- Tabla de paquetes generados (ZIP con documentos + PDF ejecutivo)

CREATE TYPE package_status AS ENUM ('GENERATING', 'READY', 'FAILED', 'DOWNLOADED', 'EXPIRED');

CREATE TABLE packages (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    generated_by BIGINT NOT NULL,
    
    -- Información del paquete
    package_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    status package_status NOT NULL DEFAULT 'GENERATING',
    
    -- Contenido del paquete
    includes_executive_pdf BOOLEAN NOT NULL DEFAULT TRUE,
    document_count INTEGER NOT NULL DEFAULT 0,
    
    -- Fechas importantes
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    downloaded_at TIMESTAMP,
    expires_at TIMESTAMP,
    
    -- Errores
    error_message TEXT,
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    
    CONSTRAINT fk_packages_client FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT fk_packages_generated_by FOREIGN KEY (generated_by) REFERENCES users(id),
    CONSTRAINT chk_packages_file_size CHECK (file_size >= 0),
    CONSTRAINT chk_packages_document_count CHECK (document_count >= 0)
);

-- Índices
CREATE INDEX idx_packages_client_id ON packages(client_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_packages_status ON packages(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_packages_generated_at ON packages(generated_at);
CREATE INDEX idx_packages_expires_at ON packages(expires_at) WHERE expires_at IS NOT NULL;
CREATE INDEX idx_packages_deleted_at ON packages(deleted_at);

-- Trigger para updated_at
CREATE TRIGGER update_packages_updated_at BEFORE UPDATE ON packages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios
COMMENT ON TABLE packages IS 'Paquetes ZIP generados con documentos del cliente y PDF ejecutivo';
COMMENT ON COLUMN packages.file_path IS 'Ruta del archivo ZIP en el sistema de almacenamiento';
COMMENT ON COLUMN packages.document_count IS 'Número de documentos incluidos en el paquete';
COMMENT ON COLUMN packages.expires_at IS 'Fecha de expiración del paquete (para limpieza automática)';
