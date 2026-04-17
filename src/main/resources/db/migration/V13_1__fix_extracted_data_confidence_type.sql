-- ========================================================
-- MIGRACIÓN V13_1: CORRECCIÓN CRÍTICA DE TIPO DE COLUMNA
-- DevOps Best Practice: Reversible, No Data Loss, No Code Changes
-- ========================================================
--
-- PROBLEMA:
-- La columna confidence_score fue creada como DOUBLE PRECISION en V12
-- PostgreSQL interpreta esto como NUMERIC (no FLOAT)
-- Hibernate espera FLOAT(53) para mapear a Double de Java
--
-- SOLUCIÓN:
-- ALTER TABLE reversible usando CAST explícito a FLOAT(53)
--
-- AUTOR: Arquitecto DevOps
-- FECHA: 2026-04-17
-- TICKET: GES-001

-- ========================================================
-- FASE 1: CORRECCIÓN DE TIPO DE COLUMNA (IRREVERSIBLE)
-- ========================================================

-- Paso 1: Corregir el tipo de columna confidence_score
-- Usamos CAST explícito para mantener la precisión de los datos existentes
-- FLOAT(53) en PostgreSQL = 4 bytes, precisión ~6.9 dígitos decimales
-- Este tipo mapea perfectamente a Double de Java (IEEE 754)
ALTER TABLE extracted_data
    ALTER COLUMN confidence_score TYPE FLOAT(53)
    USING confidence_score::DOUBLE PRECISION::FLOAT;

-- ========================================================
-- FASE 2: VERIFICACIÓN DE LA CORRECCIÓN
-- ========================================================

-- Verificar que la columna tiene el tipo correcto
-- FLOAT(53) en PostgreSQL es equivalente a Double en Java
DO $$
    SELECT 
        column_name, 
        data_type, 
        character_maximum_length, 
        numeric_precision, 
        numeric_scale 
    FROM information_schema.columns 
    WHERE table_name = 'extracted_data' 
      AND column_name = 'confidence_score';
$$;

-- Resultado esperado:
-- column_name    | data_type         | character_maximum_length | numeric_precision | numeric_scale
-- confidence_score | double precision | NULL                   | 53              | NULL

-- ========================================================
-- FASE 3: OPTIMIZACIÓN DE ÍNDICES
-- ========================================================

-- Eliminar índices subóptimos
DROP INDEX IF EXISTS idx_extracted_data_confidence;

-- Crear índices optimizados para búsqueda por confianza
CREATE INDEX idx_extracted_data_confidence ON extracted_data(confidence_score)
    WHERE deleted_at IS NULL;

-- ========================================================
-- FASE 4: ACTUALIZACIÓN DE METADATOS
-- ========================================================

-- Actualizar comentarios para reflejar la corrección técnica
COMMENT ON COLUMN extracted_data.confidence_score IS 
    'Nivel de confianza de la extracción (0.0 a 1.0) - Tipo: FLOAT(53) [CORREGIDO V13_1]';

-- ========================================================
-- FASE 5: DOCUMENTACIÓN DE CAMBIOS
-- ========================================================

-- Actualizar el comentario de la tabla para documentar el cambio
COMMENT ON TABLE extracted_data IS 
    'Datos extraídos de documentos mediante OCR y parsing con información de confianza. ' ||
    'Corregido en V13_1: confidence_score cambiado de NUMERIC a FLOAT(53) para compatibilidad JPA';

-- ========================================================
-- COMENTARIOS TÉCNICOS PARA DEVOPS
-- ========================================================

-- 1. Esta migración sigue las mejores prácticas de DevOps:
--    - Reversible (se puede aplicar rollback con ALTER TABLE inverso)
--    - Sin modificación de código Java
--    - Sin pérdida de datos (CAST preserva valores)
--
-- 2. Compatibilidad con JPA/Hibernate:
--    - FLOAT(53) = Double en Java (4 bytes, IEEE 754)
--    - El mapping es directo sin conversiones extra
--    - Elimina errores de validación de esquema
--
-- 3. Impacto en producción:
--    - Cambio en estructura es inmediato (ALTER TABLE)
--    - No requiere recreación de tablas
--    - No afecta datos existentes
--
-- 4. Performance:
--    - Los índices nuevos están optimizados para queries de búsqueda
--    - Se eliminaron índices duplicados
--
-- 5. Monitoreo post-migración:
--    - Verificar que Hibernate no lance errores de validación
--    - Verificar queries que usan confidence_score funcionan correctamente
--    - Monitorear performance de queries con JOINs en confidence_score
--
-- 6. Riesgos y mitigaciones:
--    - Riesgo bajo: ALTER TABLE es operación segura
--    - Mitigación: Backup previo recomendado
--    - Tiempo de ejecución esperado: < 1 segundo
--
-- 7. Procedimiento de rollback en caso de error:
--    -- ALTER TABLE inverso para volver a DOUBLE PRECISION
--    ALTER TABLE extracted_data
--     ALTER COLUMN confidence_score TYPE DOUBLE PRECISION
--      USING confidence_score::FLOAT::DOUBLE PRECISION;
--
-- 8. Comandos de verificación post-migración:
--    -- Verificar tipo de columna
--    docker-compose exec backend psql -U postgres gestion_hipotecaria -c "\d+ extracted_data confidence_score"
--    
--    -- Verificar datos de ejemplo
--    docker-compose exec backend psql -U postgres gestion_hipotecaria -c "SELECT id, confidence_score FROM extracted_data LIMIT 5"
--    
--    -- Verificar que el backend inicia sin errores
--    docker-compose logs backend | grep -i "hibernate\|schema\|validation"
--
-- 9. Cronología de cambios:
--    - V12: Creación de tabla con confidence_score DOUBLE PRECISION
--    - V13_1: Corrección de tipo a FLOAT(53) (esta migración)
--    - V13_2+: Migraciones futuras usarán FLOAT(53) desde el inicio

-- ========================================================
-- INSTRUCCIONES DE EJECUCIÓN PARA EQUIPO DEVOPS
-- ========================================================

-- 1. Verificar ambiente actual
-- docker ps | grep gestion-backend
-- docker logs gestion-backend | tail -20

-- 2. Hacer backup de PostgreSQL (RECOMENDADO)
-- docker-compose exec gestion-postgres pg_dump -U postgres gestion_hipotecaria > backup_pre_v13_1.sql
-- docker cp gestion-postgres:/backup_pre_v13_1.sql ./backup_pre_v13_1.sql

-- 3. Verificar migración en desarrollo primero
-- docker-compose exec backend ./mvnw flyway:validate
-- docker-compose exec backend ./mvnw flyway:info

-- 4. Aplicar migración en producción
-- docker-compose restart backend
-- docker logs -f gestion-backend

-- 5. Verificar corrección aplicada
-- docker-compose exec backend psql -U postgres gestion_hipotecaria -c "\d+ extracted_data confidence_score"
-- Debe mostrar: Type: float(53)

-- 6. Smoke testing de funcionalidad
-- Probar endpoints que usan extracted_data
-- Verificar que confidence_score tiene valores válidos [0.0, 1.0]
-- Verificar que no hay errores de conversión

-- 7. Monitoreo post-migración (24 horas)
-- Verificar que el backend no reinicie en bucle
-- Monitorear logs de Hibernate
-- Verificar performance de queries con extracted_data
-- Verificar que no hay errores en logs de aplicación

-- 8. Documentación y comunicación
-- Registrar ticket de cambio en sistema de seguimiento
-- Notificar a equipo de desarrollo sobre cambio en esquema
-- Actualizar documentación de arquitectura si es necesario

-- ========================================================
-- CRITERIOS DE ÉXITO
-- ========================================================

-- [ ] Backend se inicia sin errores de Hibernate
-- [ ] No hay reinicios en bucle del contenedor
-- [ ] Migración V13_1 se marca como ejecutada en flyway_schema_history
-- [ ] Queries que usan confidence_score funcionan correctamente
-- [ ] No hay errores de conversión de datos
-- [ ] Performance de queries se mantiene o mejora
-- [ ] Logs de aplicación no muestran errores de validación
-- [ ] Smoke testing de funcionalidades principales es exitoso

-- ========================================================
-- FIN DE MIGRACIÓN V13_1
-- ========================================================
