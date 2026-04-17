-- Corregir contraseña del usuario admin para login
-- Password: Admin123!
-- Hash BCrypt generado con strength 12 (compatible $2b$)
UPDATE users
SET password_hash = '$2b$12$3ID8N6DGNGZDw3Mihro9De/MPRGGKvVopopEwNgStFCdOewNNTGpS'
WHERE email = 'admin@defersoft.com' AND deleted_at IS NULL;
