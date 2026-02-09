-- Tabla de notificaciones del sistema

CREATE TYPE notification_type AS ENUM (
    'DOCUMENT_UPLOADED',
    'DOCUMENT_APPROVED',
    'DOCUMENT_REJECTED',
    'PACKAGE_READY',
    'CLIENT_STAGE_CHANGED',
    'SYSTEM_MESSAGE',
    'REMINDER'
);

CREATE TYPE notification_channel AS ENUM ('IN_APP', 'EMAIL', 'BOTH');

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    notification_type notification_type NOT NULL,
    channel notification_channel NOT NULL DEFAULT 'BOTH',
    
    -- Contenido
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    
    -- Metadata
    related_entity_type VARCHAR(50),
    related_entity_id BIGINT,
    
    -- Estado
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP,
    
    -- Email
    email_sent BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent_at TIMESTAMP,
    email_error TEXT,
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Índices
CREATE INDEX idx_notifications_user_id ON notifications(user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_notifications_type ON notifications(notification_type);
CREATE INDEX idx_notifications_is_read ON notifications(is_read) WHERE is_read = FALSE AND deleted_at IS NULL;
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
CREATE INDEX idx_notifications_deleted_at ON notifications(deleted_at);

-- Trigger para updated_at
CREATE TRIGGER update_notifications_updated_at BEFORE UPDATE ON notifications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios
COMMENT ON TABLE notifications IS 'Notificaciones del sistema (in-app y email)';
COMMENT ON COLUMN notifications.channel IS 'Canal de notificación: IN_APP, EMAIL, o BOTH';
COMMENT ON COLUMN notifications.related_entity_type IS 'Tipo de entidad relacionada (ej: Document, Client, Package)';
COMMENT ON COLUMN notifications.related_entity_id IS 'ID de la entidad relacionada';
