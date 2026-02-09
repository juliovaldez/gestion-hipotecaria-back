package com.defersoft.gestion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad de dominio: Documento.
 * 
 * Representa un documento subido por un cliente.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    
    private Long id;
    private Long clientId;
    private DocumentType documentType;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    private DocumentStatus status;
    private LocalDateTime uploadDate;
    
    // Información de revisión
    private Long reviewedBy;
    private LocalDateTime reviewedAt;
    private String rejectionReason;
    
    // Metadata
    private LocalDate expiryDate;
    private String notes;
    
    // Auditoría
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime deletedAt;
    
    /**
     * Aprueba el documento
     */
    public void approve(Long reviewerId) {
        this.status = DocumentStatus.APPROVED;
        this.reviewedBy = reviewerId;
        this.reviewedAt = LocalDateTime.now();
        this.rejectionReason = null;
    }
    
    /**
     * Rechaza el documento
     */
    public void reject(Long reviewerId, String reason) {
        this.status = DocumentStatus.REJECTED;
        this.reviewedBy = reviewerId;
        this.reviewedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }
    
    /**
     * Verifica si el documento está pendiente de revisión
     */
    public boolean isPending() {
        return DocumentStatus.PENDING.equals(this.status);
    }
    
    /**
     * Verifica si el documento está aprobado
     */
    public boolean isApproved() {
        return DocumentStatus.APPROVED.equals(this.status);
    }
    
    /**
     * Verifica si el documento ha expirado
     */
    public boolean isExpired() {
        if (DocumentStatus.EXPIRED.equals(this.status)) {
            return true;
        }
        return this.expiryDate != null && this.expiryDate.isBefore(LocalDate.now());
    }
    
    /**
     * Verifica si el documento está activo
     */
    public boolean isActive() {
        return this.deletedAt == null;
    }
    
    /**
     * Soft delete del documento
     */
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}
