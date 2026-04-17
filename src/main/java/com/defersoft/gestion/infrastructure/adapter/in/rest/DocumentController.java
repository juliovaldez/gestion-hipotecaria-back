package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.document.DocumentResponse;
import com.defersoft.gestion.application.service.DocumentService;
import com.defersoft.gestion.domain.model.DocumentType;
import com.defersoft.gestion.infrastructure.adapter.out.storage.MinioStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {
    
    private final DocumentService documentService;
    private final MinioStorageService storageService;
    
    @GetMapping("/types")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<java.util.Map<String, Object>>> getDocumentTypes() {
        List<java.util.Map<String, Object>> types = java.util.Arrays.stream(DocumentType.values())
                .map(dt -> {
                    java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
                    map.put("id", dt.name());
                    map.put("name", dt.name());
                    map.put("label", formatDocumentTypeLabel(dt));
                    map.put("isMandatory", isMandatoryDocument(dt));
                    return map;
                })
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(types);
    }

    private String formatDocumentTypeLabel(DocumentType dt) {
        return switch (dt) {
            case INE -> "Identificación Oficial (INE/IFE)";
            case PROOF_OF_ADDRESS -> "Comprobante de Domicilio";
            case PROOF_OF_INCOME -> "Comprobante de Ingresos";
            case TAX_RETURN -> "Declaración de Impuestos";
            case BANK_STATEMENT -> "Estado de Cuenta Bancario";
            case EMPLOYMENT_LETTER -> "Carta de Empleo";
            case CREDIT_BUREAU -> "Buró de Crédito";
            case PROPERTY_APPRAISAL -> "Avalúo del Inmueble";
            case PROPERTY_DEED -> "Escritura del Inmueble";
            case MARRIAGE_CERTIFICATE -> "Acta de Matrimonio";
            case OTHER -> "Otro Documento";
        };
    }

    private boolean isMandatoryDocument(DocumentType dt) {
        return switch (dt) {
            case INE, PROOF_OF_ADDRESS, PROOF_OF_INCOME, BANK_STATEMENT -> true;
            default -> false;
        };
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("clientId") Long clientId,
            @RequestParam("documentType") DocumentType documentType,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.uploadDocument(clientId, documentType, file));
    }
    
    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(documentService.getDocumentsByClient(clientId));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<DocumentResponse> getDocumentById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentById(id));
    }
    
    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        try {
            DocumentResponse document = documentService.getDocumentById(id);
            
            // Descargar desde MinIO
            InputStream inputStream = storageService.downloadFile(
                    storageService.getDocumentsBucket(), 
                    document.getFilePath());
            
            Resource resource = new InputStreamResource(inputStream);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(document.getMimeType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + document.getFileName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("Could not download file", e);
        }
    }
    
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<DocumentResponse> approveDocument(
            @PathVariable Long id,
            Authentication authentication) {
        Long reviewerId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(documentService.approveDocument(id, reviewerId));
    }
    
    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<DocumentResponse> rejectDocument(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            Authentication authentication) {
        Long reviewerId = (Long) authentication.getPrincipal();
        String reason = request.get("reason");
        return ResponseEntity.ok(documentService.rejectDocument(id, reviewerId, reason));
    }
}
