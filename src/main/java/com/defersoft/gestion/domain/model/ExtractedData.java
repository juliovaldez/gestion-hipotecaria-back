package com.defersoft.gestion.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Datos extraídos de documentos mediante OCR
 * Almacena información estructurada en formato JSONB
 */
@Entity
@Table(name = "extracted_data")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "extraction_type", nullable = false)
    private ExtractionType extractionType;

    /**
     * Datos extraídos en formato JSON
     * Estructura: { "fieldName": {"value": "...", "confidence": 0.95, "source": "OCR"} }
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "structured_data", columnDefinition = "JSONB", nullable = false)
    private Map<String, Object> structuredData;

    /**
     * Puntaje de confianza general de la extracción (0.0 a 1.0)
     */
    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;

    /**
     * Campos que no pudieron extraerse con confianza
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "low_confidence_fields", columnDefinition = "JSONB")
    private Map<String, String> lowConfidenceFields;

    /**
     * Discrepancias detectadas contra el perfil del cliente
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "discrepancies", columnDefinition = "JSONB")
    private Map<String, DiscrepancyInfo> discrepancies;

    /**
     * Estado de procesamiento
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false)
    private ProcessingStatus processingStatus;

    /**
     * Mensaje de error si falló la extracción
     */
    @Column(name = "error_message")
    private String errorMessage;

    /**
     * Número de intento de extracción (reintentos automáticos)
     */
    @Column(name = "extraction_attempt")
    private Integer extractionAttempt = 1;

    /**
     * ID del job de procesamiento (para tracking)
     */
    @Column(name = "job_id")
    private String jobId;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Tipos de extracción soportados
     */
    public enum ExtractionType {
        INE_FRONT,
        INE_BACK,
        PROOF_OF_INCOME,
        BANK_STATEMENT,
        PROOF_OF_ADDRESS,
        TAX_RETURN,
        EMPLOYMENT_LETTER,
        BIRTH_CERTIFICATE,
        MARRIAGE_CERTIFICATE,
        CURP,
        RFC
    }

    /**
     * Estado del procesamiento
     */
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED,
        PARTIAL,
        VALIDATED
    }

    /**
     * Información de discrepancia
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiscrepancyInfo {
        private String profileValue;
        private String extractedValue;
        private String fieldType;
        private DiscrepancyType discrepancyType;

        public enum DiscrepancyType {
            MISMATCH,
            MISSING_IN_PROFILE,
            MISSING_IN_DOCUMENT,
            FORMAT_INVALID
        }
    }
}
