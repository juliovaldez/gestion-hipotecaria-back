package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.document.DocumentResponse;
import com.defersoft.gestion.domain.model.DocumentStatus;
import com.defersoft.gestion.domain.model.DocumentType;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.DocumentEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.DocumentJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.storage.MinioStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {
    
    private final DocumentJpaRepository documentRepository;
    private final MinioStorageService storageService;
    
    @Transactional
    public DocumentResponse uploadDocument(Long clientId, DocumentType documentType, MultipartFile file) {
        // Almacenar en MinIO y obtener la key del objeto
        String documentKey = storageService.storeDocument(file, clientId, documentType.name().toLowerCase());
        
        DocumentEntity document = DocumentEntity.builder()
                .clientId(clientId)
                .documentType(documentType)
                .fileName(file.getOriginalFilename())
                .filePath(documentKey) // Ahora guarda la key de MinIO
                .fileSize(file.getSize())
                .mimeType(file.getContentType())
                .status(DocumentStatus.PENDING)
                .uploadDate(LocalDateTime.now())
                .build();
        
        document = documentRepository.save(document);
        log.info("Document uploaded to MinIO for client {}: {} (key: {})", 
                clientId, file.getOriginalFilename(), documentKey);
        
        return mapToResponse(document);
    }
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByClient(Long clientId) {
        return documentRepository.findAllByClientIdAndDeletedAtIsNull(clientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(Long id) {
        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        return mapToResponse(document);
    }
    
    @Transactional
    public DocumentResponse approveDocument(Long id, Long reviewerId) {
        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        
        document.setStatus(DocumentStatus.APPROVED);
        document.setReviewedBy(reviewerId);
        document.setReviewedAt(LocalDateTime.now());
        document.setRejectionReason(null);
        
        document = documentRepository.save(document);
        log.info("Document approved: {}", id);
        
        return mapToResponse(document);
    }
    
    @Transactional
    public DocumentResponse rejectDocument(Long id, Long reviewerId, String reason) {
        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        
        document.setStatus(DocumentStatus.REJECTED);
        document.setReviewedBy(reviewerId);
        document.setReviewedAt(LocalDateTime.now());
        document.setRejectionReason(reason);
        
        document = documentRepository.save(document);
        log.info("Document rejected: {}", id);
        
        return mapToResponse(document);
    }
    
    private DocumentResponse mapToResponse(DocumentEntity entity) {
        return DocumentResponse.builder()
                .id(entity.getId())
                .clientId(entity.getClientId())
                .documentType(entity.getDocumentType())
                .fileName(entity.getFileName())
                .filePath(entity.getFilePath())
                .fileSize(entity.getFileSize())
                .mimeType(entity.getMimeType())
                .status(entity.getStatus())
                .uploadDate(entity.getUploadDate())
                .reviewedBy(entity.getReviewedBy())
                .reviewedAt(entity.getReviewedAt())
                .rejectionReason(entity.getRejectionReason())
                .expiryDate(entity.getExpiryDate())
                .notes(entity.getNotes())
                .build();
    }
}
