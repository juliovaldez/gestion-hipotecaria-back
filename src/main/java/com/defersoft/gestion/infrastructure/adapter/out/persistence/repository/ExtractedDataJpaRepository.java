package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.ExtractedDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para datos extraídos
 */
@Repository
public interface ExtractedDataJpaRepository extends JpaRepository<ExtractedDataEntity, Long> {

    /**
     * Buscar datos extraídos por documento
     */
    Optional<ExtractedDataEntity> findByDocumentIdAndDeletedAtIsNull(Long documentId);

    /**
     * Buscar todos los datos extraídos de un cliente
     */
    List<ExtractedDataEntity> findByClientIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long clientId);

    /**
     * Buscar datos extraídos por cliente y tipo de documento
     */
    List<ExtractedDataEntity> findByClientIdAndExtractionTypeAndDeletedAtIsNull(Long clientId, String extractionType);

    /**
     * Buscar datos extraídos con bajo confidence score
     */
    @Query("SELECT e FROM ExtractedDataEntity e WHERE e.confidenceScore < :threshold AND e.deletedAt IS NULL AND e.processingStatus = 'COMPLETED'")
    List<ExtractedDataEntity> findByLowConfidenceScore(@Param("threshold") double threshold);

    /**
     * Buscar datos extraídos con discrepancias
     */
    @Query("SELECT e FROM ExtractedDataEntity e WHERE e.discrepancies IS NOT NULL AND SIZE(e.discrepancies) > 0 AND e.deletedAt IS NULL")
    List<ExtractedDataEntity> findByWithDiscrepancies();

    /**
     * Buscar datos extraídos por estado de procesamiento
     */
    List<ExtractedDataEntity> findByProcessingStatusAndDeletedAtIsNull(String status);

    /**
     * Buscar datos extraídos por job ID
     */
    Optional<ExtractedDataEntity> findByJobId(String jobId);

    /**
     * Contar datos extraídos por cliente
     */
    long countByClientIdAndDeletedAtIsNull(Long clientId);
}
