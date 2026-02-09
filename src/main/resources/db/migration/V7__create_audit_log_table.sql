-- Tabla de auditoría para rastrear acciones importantes

CREATE TYPE audit_action AS ENUM (
    'CREATE',
    'UPDATE',
    'DELETE',
    'LOGIN',
    'LOGOUT',
    'FAILED_LOGIN',
    'PASSWORD_CHANGE',
    'DOCUMENT_UPLOAD',
    'DOCUMENT_APPROVE',
    'DOCUMENT_REJECT',
    'PACKAGE_GENERATE',
    'PACKAGE_DOWNLOAD',
    'CLIENT_STAGE_CHANGE'
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    action audit_action NOT NULL,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    
    -- Detalles de la acción
    description TEXT,
    old_values JSONB,
    new_values JSONB,
    
    -- Información de la sesión
    ip_address VARCHAR(45),
    user_agent TEXT,
    
    -- Timestamp
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_audit_log_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Índices para consultas de auditoría
CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
CREATE INDEX idx_audit_log_action ON audit_log(action);
CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at);

-- Particionamiento por fecha (opcional, para mejor performance con muchos registros)
-- Se puede implementar después si es necesario

-- Comentarios
COMMENT ON TABLE audit_log IS 'Registro de auditoría de todas las acciones importantes del sistema';
COMMENT ON COLUMN audit_log.old_values IS 'Valores anteriores en formato JSON (para UPDATE)';
COMMENT ON COLUMN audit_log.new_values IS 'Valores nuevos en formato JSON (para CREATE/UPDATE)';
COMMENT ON COLUMN audit_log.ip_address IS 'Dirección IP desde donde se realizó la acción';
