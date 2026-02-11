-- Convertir columnas enum de clients a VARCHAR para compatibilidad con JPA EnumType.STRING

ALTER TABLE clients
    ALTER COLUMN marital_status TYPE VARCHAR(50) USING marital_status::text;

ALTER TABLE clients
    ALTER COLUMN employment_type TYPE VARCHAR(50) USING employment_type::text;

ALTER TABLE clients
    ALTER COLUMN stage TYPE VARCHAR(50) USING stage::text;

-- Eliminar los tipos enum que ya no se usan
DROP TYPE IF EXISTS client_stage;
DROP TYPE IF EXISTS employment_type;
DROP TYPE IF EXISTS marital_status;
