package com.defersoft.gestion.infrastructure.adapter.out.persistence.entity;

import com.defersoft.gestion.domain.model.ExtractedData;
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
 * Entidad JPA para datos extraídos de documentos
 */
@Entity
@Table(name = "extracted_data")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "extraction_type", nullable = false)
    private ExtractedData.ExtractionType extractionType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "structured_data", columnDefinition = "JSONB", nullable = false)
    private Map<String, Object> structuredData;

    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "low_confidence_fields", columnDefinition = "JSONB")
    private Map<String, String> lowConfidenceFields;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "discrepancies", columnDefinition = "JSONB")
    private Map<String, Object> discrepancies;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false)
    private ExtractedData.ProcessingStatus processingStatus;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "extraction_attempt")
    private Integer extractionAttempt = 1;

    @Column(name = "job_id")
    private String jobId;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
