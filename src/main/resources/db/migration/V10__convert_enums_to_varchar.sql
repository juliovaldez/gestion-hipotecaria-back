-- Convertir columnas enum de users a varchar para compatibilidad con Hibernate
-- Esto evita el conflicto "column is of type user_status but expression is of type character varying"
ALTER TABLE users 
  ALTER COLUMN status TYPE varchar(50) USING status::text,
  ALTER COLUMN user_type TYPE varchar(50) USING user_type::text;
