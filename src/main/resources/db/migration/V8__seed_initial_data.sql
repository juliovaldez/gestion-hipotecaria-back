-- Datos iniciales del sistema

-- Usuario administrador por defecto
-- Password: Admin123! (debe cambiarse en producción)
-- Hash BCrypt generado con strength 12
INSERT INTO users (email, password_hash, user_type, status, email_verified, created_at, updated_at)
VALUES (
    'admin@defersoft.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSRelgyG',
    'ADMINISTRATOR',
    'ACTIVE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Comentarios sobre datos de prueba
COMMENT ON TABLE users IS 'Usuario admin inicial: admin@defersoft.com / Admin123!';
