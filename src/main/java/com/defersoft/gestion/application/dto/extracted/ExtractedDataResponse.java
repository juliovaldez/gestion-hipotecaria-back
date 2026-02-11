package com.defersoft.gestion.application.dto.extracted;

import com.defersoft.gestion.domain.model.ExtractedData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Respuesta con datos extraídos de un documento
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedDataResponse {

    private Long id;
    private Long documentId;
    private Long clientId;
    private ExtractedData.ExtractionType extractionType;
    private Map<String, Object> structuredData;
    private Double confidenceScore;
    private Map<String, ExtractedData.DiscrepancyInfo> discrepancies;
    private ExtractedData.ProcessingStatus processingStatus;
    private String errorMessage;
    private LocalDateTime processedAt;
    private LocalDateTime createdAt;

    /**
     * Indica si hay datos con baja confianza
     */
    private Boolean hasLowConfidenceFields;

    /**
     * Indica si hay discrepancias con el perfil
     */
    private Boolean hasDiscrepancies;

    /**
     * Número de campos extraídos
     */
    private Integer extractedFieldsCount;

    /**
     * Número de campos con discrepancias
     */
    private Integer discrepanciesCount;

    public static ExtractedDataResponse fromEntity(ExtractedData extractedData) {
        return ExtractedDataResponse.builder()
                .id(extractedData.getId())
                .documentId(extractedData.getDocumentId())
                .clientId(extractedData.getClientId())
                .extractionType(extractedData.getExtractionType())
                .structuredData(extractedData.getStructuredData())
                .confidenceScore(extractedData.getConfidenceScore())
                .discrepancies(extractedData.getDiscrepancies())
                .processingStatus(extractedData.getProcessingStatus())
                .errorMessage(extractedData.getErrorMessage())
                .processedAt(extractedData.getProcessedAt())
                .createdAt(extractedData.getCreatedAt())
                .hasLowConfidenceFields(extractedData.getLowConfidenceFields() != null && !extractedData.getLowConfidenceFields().isEmpty())
                .hasDiscrepancies(extractedData.getDiscrepancies() != null && !extractedData.getDiscrepancies().isEmpty())
                .extractedFieldsCount(extractedData.getStructuredData() != null ? extractedData.getStructuredData().size() : 0)
                .discrepanciesCount(extractedData.getDiscrepancies() != null ? extractedData.getDiscrepancies().size() : 0)
                .build();
    }
}
