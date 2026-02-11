package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.extracted.ExtractionRequest;
import com.defersoft.gestion.application.dto.extracted.ExtractedDataResponse;
import com.defersoft.gestion.domain.model.ExtractedData;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.ClientEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.DocumentEntity;
import com.defersoft.gestion.domain.port.ExtractedDataRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.DocumentJpaRepository;
import com.defersoft.gestion.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de datos extraídos de documentos mediante OCR
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExtractedDataService {

    private final ExtractedDataRepository extractedDataRepository;
    private final DocumentJpaRepository documentJpaRepository;
    private final ClientJpaRepository clientJpaRepository;

    /**
     * Iniciar extracción de datos de un documento
     */
    @Transactional
    public ExtractedDataResponse initiateExtraction(ExtractionRequest request) {
        log.info("Iniciando extracción de datos para documento: {}", request.getDocumentId());

        // Validar documento existe
        DocumentEntity documentEntity = documentJpaRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado"));

        // Validar cliente existe
        ClientEntity clientEntity = clientJpaRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        // Verificar si ya existe extracción para este documento
        if (!request.getForceReprocess()) {
            Optional<ExtractedData> existing = extractedDataRepository.findByDocumentIdAndDeletedAtIsNull(request.getDocumentId());
            if (existing.isPresent()) {
                log.info("Datos ya extraídos previamente para documento: {}", request.getDocumentId());
                return ExtractedDataResponse.fromEntity(existing.get());
            }
        }

        // Crear registro de extracción en estado PENDING
        ExtractedData extractedData = ExtractedData.builder()
                .documentId(request.getDocumentId())
                .clientId(request.getClientId())
                .extractionType(mapExtractionType(request.getExtractionType()))
                .processingStatus(ExtractedData.ProcessingStatus.PENDING)
                .confidenceScore(0.0)
                .structuredData(new HashMap<>())
                .extractionAttempt(1)
                .jobId(UUID.randomUUID().toString())
                .build();

        extractedData = extractedDataRepository.save(extractedData);

        // TODO: Enviar mensaje a cola para procesamiento asíncrono con servicio Python IA

        log.info("Extracción iniciada con jobId: {}", extractedData.getJobId());

        return ExtractedDataResponse.fromEntity(extractedData);
    }

    /**
     * Procesar resultado de extracción desde servicio IA
     */
    @Transactional
    public ExtractedDataResponse processExtractionResult(Long extractedDataId, Map<String, Object> structuredData,
                                                       Double confidenceScore, Map<String, String> lowConfidenceFields) {
        log.info("Procesando resultado de extracción para ID: {}", extractedDataId);

        ExtractedData extractedData = extractedDataRepository.findById(extractedDataId)
                .orElseThrow(() -> new ResourceNotFoundException("Datos extraídos no encontrados"));

        extractedData.setStructuredData(structuredData);
        extractedData.setConfidenceScore(confidenceScore);
        extractedData.setLowConfidenceFields(lowConfidenceFields);
        extractedData.setProcessingStatus(confidenceScore >= 0.7 ?
                ExtractedData.ProcessingStatus.COMPLETED : ExtractedData.ProcessingStatus.PARTIAL);
        extractedData.setProcessedAt(LocalDateTime.now());

        // Si se solicita, validar contra perfil del cliente
        extractedData = validateAgainstProfile(extractedData);

        extractedData = extractedDataRepository.save(extractedData);

        log.info("Extracción completada con confidence score: {}", confidenceScore);

        return ExtractedDataResponse.fromEntity(extractedData);
    }

    /**
     * Marcar extracción como fallida
     */
    @Transactional
    public void markAsFailed(Long extractedDataId, String errorMessage) {
        log.error("Extracción fallida para ID: {} - Error: {}", extractedDataId, errorMessage);

        ExtractedData extractedData = extractedDataRepository.findById(extractedDataId)
                .orElseThrow(() -> new ResourceNotFoundException("Datos extraídos no encontrados"));

        extractedData.setProcessingStatus(ExtractedData.ProcessingStatus.FAILED);
        extractedData.setErrorMessage(errorMessage);

        extractedDataRepository.save(extractedData);
    }

    /**
     * Obtener datos extraídos por documento
     */
    public ExtractedDataResponse getByDocumentId(Long documentId) {
        ExtractedData extractedData = extractedDataRepository.findByDocumentIdAndDeletedAtIsNull(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Datos extraídos no encontrados para este documento"));
        return ExtractedDataResponse.fromEntity(extractedData);
    }

    /**
     * Obtener todos los datos extraídos de un cliente
     */
    public List<ExtractedDataResponse> getByClientId(Long clientId) {
        List<ExtractedData> extractedDataList = extractedDataRepository.findByClientIdAndDeletedAtIsNullOrderByCreatedAtDesc(clientId);
        return extractedDataList.stream()
                .map(ExtractedDataResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtener datos extraídos con discrepancias
     */
    public List<ExtractedDataResponse> getByClientIdWithDiscrepancies(Long clientId) {
        List<ExtractedData> extractedDataList = extractedDataRepository.findByClientIdAndDeletedAtIsNullOrderByCreatedAtDesc(clientId);
        return extractedDataList.stream()
                .filter(ed -> ed.getDiscrepancies() != null && !ed.getDiscrepancies().isEmpty())
                .map(ExtractedDataResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Validar datos extraídos contra el perfil del cliente
     */
    private ExtractedData validateAgainstProfile(ExtractedData extractedData) {
        ClientEntity clientEntity = clientJpaRepository.findById(extractedData.getClientId())
                .orElse(null);

        if (clientEntity == null) {
            return extractedData;
        }

        Map<String, ExtractedData.DiscrepancyInfo> discrepancies = new HashMap<>();

        // Validar nombre completo
        String extractedName = extractString(extractedData.getStructuredData(), "nombre_completo", "name", "nombre");
        if (extractedName != null) {
            String profileName = clientEntity.getFirstName() + " " + clientEntity.getLastName() +
                    (clientEntity.getSecondLastName() != null ? " " + clientEntity.getSecondLastName() : "");
            if (!normalizeString(extractedName).equals(normalizeString(profileName))) {
                discrepancies.put("nombre_completo", new ExtractedData.DiscrepancyInfo(
                        profileName, extractedName, "nombre",
                        ExtractedData.DiscrepancyInfo.DiscrepancyType.MISMATCH
                ));
            }
        }

        // Validar RFC
        String extractedRfc = extractString(extractedData.getStructuredData(), "rfc", "RFC");
        if (extractedRfc != null && clientEntity.getRfc() != null) {
            if (!extractedRfc.equalsIgnoreCase(clientEntity.getRfc())) {
                discrepancies.put("rfc", new ExtractedData.DiscrepancyInfo(
                        clientEntity.getRfc(), extractedRfc, "RFC",
                        ExtractedData.DiscrepancyInfo.DiscrepancyType.MISMATCH
                ));
            }
        }

        // Validar CURP
        String extractedCurp = extractString(extractedData.getStructuredData(), "curp", "CURP");
        if (extractedCurp != null && clientEntity.getCurp() != null) {
            if (!extractedCurp.equalsIgnoreCase(clientEntity.getCurp())) {
                discrepancies.put("curp", new ExtractedData.DiscrepancyInfo(
                        clientEntity.getCurp(), extractedCurp, "CURP",
                        ExtractedData.DiscrepancyInfo.DiscrepancyType.MISMATCH
                ));
            }
        }

        // Validar fecha de nacimiento
        String extractedDob = extractString(extractedData.getStructuredData(), "fecha_nacimiento", "fecha_nacimiento", "date_of_birth");
        if (extractedDob != null && clientEntity.getDateOfBirth() != null) {
            String profileDob = clientEntity.getDateOfBirth().toString();
            if (!extractedDob.equals(profileDob)) {
                discrepancies.put("fecha_nacimiento", new ExtractedData.DiscrepancyInfo(
                        profileDob, extractedDob, "fecha_nacimiento",
                        ExtractedData.DiscrepancyInfo.DiscrepancyType.MISMATCH
                ));
            }
        }

        if (!discrepancies.isEmpty()) {
            extractedData.setDiscrepancies(discrepancies);
        }

        return extractedData;
    }

    /**
     * Extraer string de mapa anidado
     */
    private String extractString(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value instanceof String) {
                return (String) value;
            } else if (value instanceof Map) {
                Map<?, ?> nestedMap = (Map<?, ?>) value;
                Object nestedValue = nestedMap.get("value");
                if (nestedValue instanceof String) {
                    return (String) nestedValue;
                }
            }
        }
        return null;
    }

    /**
     * Normalizar string para comparación (quitar acentos, mayúsculas, espacios)
     */
    private String normalizeString(String str) {
        if (str == null) return "";
        return str.toUpperCase()
                .replaceAll("[ÁÀÂÃ]", "A")
                .replaceAll("[ÉÈÊË]", "E")
                .replaceAll("[ÍÌÎÏ]", "I")
                .replaceAll("[ÓÒÔÕ]", "O")
                .replaceAll("[ÚÙÛÜ]", "U")
                .replaceAll("[Ñ]", "N")
                .replaceAll("\\s+", "")
                .trim();
    }

    private ExtractedData.ExtractionType mapExtractionType(ExtractionRequest.ExtractionTypeRequest requestType) {
        return ExtractedData.ExtractionType.valueOf(requestType.name());
    }

    /**
     * Reintentar extracciones fallidas
     */
    @Transactional
    public void retryFailedExtractions() {
        List<ExtractedData> failedExtractions = extractedDataRepository
                .findByProcessingStatusAndDeletedAtIsNull(ExtractedData.ProcessingStatus.FAILED);

        for (ExtractedData extraction : failedExtractions) {
            if (extraction.getExtractionAttempt() < 3) {
                extraction.setExtractionAttempt(extraction.getExtractionAttempt() + 1);
                extraction.setProcessingStatus(ExtractedData.ProcessingStatus.PENDING);
                extraction.setErrorMessage(null);
                extractedDataRepository.save(extraction);

                // TODO: Re-encolar para procesamiento

                log.info("Reintentando extracción para documento: {} - Intento: {}",
                        extraction.getDocumentId(), extraction.getExtractionAttempt());
            }
        }
    }
}
