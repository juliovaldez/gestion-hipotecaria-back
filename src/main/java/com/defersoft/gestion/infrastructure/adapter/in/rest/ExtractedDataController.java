package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.extracted.ExtractedDataResponse;
import com.defersoft.gestion.application.dto.extracted.ExtractionRequest;
import com.defersoft.gestion.application.service.ExtractedDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para datos extraídos de documentos
 */
@RestController
@RequestMapping("/api/v1/extracted-data")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Extracted Data", description = "Gestión de datos extraídos mediante OCR")
public class ExtractedDataController {

    private final ExtractedDataService extractedDataService;

    @PostMapping("/extract")
    @Operation(summary = "Iniciar extracción de datos", description = "Inicia el proceso de extracción OCR de un documento")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<ExtractedDataResponse> initiateExtraction(@Valid @RequestBody ExtractionRequest request) {
        log.info("Iniciando extracción para documento: {}", request.getDocumentId());
        ExtractedDataResponse response = extractedDataService.initiateExtraction(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/document/{documentId}")
    @Operation(summary = "Obtener datos extraídos por documento", description = "Retorna los datos extraídos de un documento específico")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR', 'CLIENT')")
    public ResponseEntity<ExtractedDataResponse> getByDocumentId(@PathVariable Long documentId) {
        ExtractedDataResponse response = extractedDataService.getByDocumentId(documentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Obtener todos los datos extraídos de un cliente", description = "Retorna todos los datos extraídos de documentos de un cliente")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<List<ExtractedDataResponse>> getByClientId(@PathVariable Long clientId) {
        List<ExtractedDataResponse> response = extractedDataService.getByClientId(clientId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/client/{clientId}/discrepancies")
    @Operation(summary = "Obtener datos con discrepancias", description = "Retorna únicamente los datos extraídos que tienen discrepancias con el perfil")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<List<ExtractedDataResponse>> getDiscrepanciesByClientId(@PathVariable Long clientId) {
        List<ExtractedDataResponse> response = extractedDataService.getByClientIdWithDiscrepancies(clientId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/retry-failed")
    @Operation(summary = "Reintentar extracciones fallidas", description = "Reinicia el procesamiento de extracciones que fallaron")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<String> retryFailedExtractions() {
        extractedDataService.retryFailedExtractions();
        return ResponseEntity.ok("Reintentos iniciados");
    }
}
