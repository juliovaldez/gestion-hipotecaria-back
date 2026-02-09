-- Tabla de usuarios base del sistema
-- Soporta 3 tipos de usuarios: BROKER, CLIENT, ADMINISTRATOR

CREATE TYPE user_type AS ENUM ('BROKER', 'CLIENT', 'ADMINISTRATOR');
CREATE TYPE user_status AS ENUM ('ACTIVE', 'INACTIVE', 'PENDING_VERIFICATION', 'SUSPENDED');

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    user_type user_type NOT NULL,
    status user_status NOT NULL DEFAULT 'PENDING_VERIFICATION',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    email_verified_at TIMESTAMP,
    last_login_at TIMESTAMP,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    CONSTRAINT fk_users_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_users_updated_by FOREIGN KEY (updated_by) REFERENCES users(id)
);

-- Índices para optimizar consultas
CREATE INDEX idx_users_email ON users(email) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_type ON users(user_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_status ON users(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_deleted_at ON users(deleted_at);

-- Trigger para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comentarios para documentación
COMMENT ON TABLE users IS 'Tabla base de usuarios del sistema (Brokers, Clientes, Administradores)';
COMMENT ON COLUMN users.email IS 'Email único del usuario, usado para login';
COMMENT ON COLUMN users.password_hash IS 'Hash BCrypt de la contraseña';
COMMENT ON COLUMN users.user_type IS 'Tipo de usuario: BROKER, CLIENT, ADMINISTRATOR';
COMMENT ON COLUMN users.status IS 'Estado del usuario: ACTIVE, INACTIVE, PENDING_VERIFICATION, SUSPENDED';
COMMENT ON COLUMN users.failed_login_attempts IS 'Contador de intentos fallidos de login';
COMMENT ON COLUMN users.locked_until IS 'Fecha hasta la cual la cuenta está bloqueada por intentos fallidos';
COMMENT ON COLUMN users.deleted_at IS 'Soft delete: fecha de eliminación lógica';
