package com.defersoft.gestion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad de dominio: Paquete.
 * 
 * Representa un paquete ZIP generado con documentos del cliente y PDF ejecutivo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Package {
    
    private Long id;
    private Long clientId;
    private Long generatedBy;
    
    // Información del paquete
    private String packageName;
    private String filePath;
    private Long fileSize;
    private PackageStatus status;
    
    // Contenido del paquete
    private Boolean includesExecutivePdf;
    private Integer documentCount;
    
    // Fechas importantes
    private LocalDateTime generatedAt;
    private LocalDateTime downloadedAt;
    private LocalDateTime expiresAt;
    
    // Errores
    private String errorMessage;
    
    // Auditoría
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    
    /**
     * Marca el paquete como listo
     */
    public void markAsReady() {
        this.status = PackageStatus.READY;
        this.generatedAt = LocalDateTime.now();
    }
    
    /**
     * Marca el paquete como fallido
     */
    public void markAsFailed(String error) {
        this.status = PackageStatus.FAILED;
        this.errorMessage = error;
    }
    
    /**
     * Marca el paquete como descargado
     */
    public void markAsDownloaded() {
        if (PackageStatus.READY.equals(this.status)) {
            this.status = PackageStatus.DOWNLOADED;
            this.downloadedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Verifica si el paquete está listo para descargar
     */
    public boolean isReady() {
        return PackageStatus.READY.equals(this.status) && !isExpired();
    }
    
    /**
     * Verifica si el paquete ha expirado
     */
    public boolean isExpired() {
        if (PackageStatus.EXPIRED.equals(this.status)) {
            return true;
        }
        return this.expiresAt != null && this.expiresAt.isBefore(LocalDateTime.now());
    }
    
    /**
     * Verifica si el paquete está activo
     */
    public boolean isActive() {
        return this.deletedAt == null;
    }
    
    /**
     * Soft delete del paquete
     */
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}
