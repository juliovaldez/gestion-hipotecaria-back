package com.defersoft.gestion.domain.port;

import com.defersoft.gestion.domain.model.ExtractedData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para datos extraídos de documentos
 */
@Repository
public interface ExtractedDataRepository extends JpaRepository<ExtractedData, Long> {

    /**
     * Buscar datos extraídos por documento
     */
    Optional<ExtractedData> findByDocumentIdAndDeletedAtIsNull(Long documentId);

    /**
     * Buscar todos los datos extraídos de un cliente
     */
    List<ExtractedData> findByClientIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long clientId);

    /**
     * Buscar datos extraídos por cliente y tipo de documento
     */
    List<ExtractedData> findByClientIdAndExtractionTypeAndDeletedAtIsNull(Long clientId, ExtractedData.ExtractionType extractionType);

    /**
     * Buscar datos extraídos con bajo confidence score
     */
    @Query("SELECT e FROM ExtractedData e WHERE e.confidenceScore < :threshold AND e.deletedAt IS NULL AND e.processingStatus = 'COMPLETED'")
    List<ExtractedData> findByLowConfidenceScore(@Param("threshold") double threshold);

    /**
     * Buscar datos extraídos con discrepancias
     */
    @Query("SELECT e FROM ExtractedData e WHERE e.discrepancies IS NOT NULL AND SIZE(e.discrepancies) > 0 AND e.deletedAt IS NULL")
    List<ExtractedData> findByWithDiscrepancies();

    /**
     * Buscar datos extraídos por estado de procesamiento
     */
    List<ExtractedData> findByProcessingStatusAndDeletedAtIsNull(ExtractedData.ProcessingStatus status);

    /**
     * Buscar datos extraídos por job ID
     */
    Optional<ExtractedData> findByJobId(String jobId);

    /**
     * Contar datos extraídos por cliente
     */
    long countByClientIdAndDeletedAtIsNull(Long clientId);
}
