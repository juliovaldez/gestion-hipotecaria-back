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
