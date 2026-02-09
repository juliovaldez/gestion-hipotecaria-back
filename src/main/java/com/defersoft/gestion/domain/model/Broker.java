package com.defersoft.gestion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad de dominio: Broker (Asesor Hipotecario).
 * 
 * Representa la información específica de un broker/asesor.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Broker {
    
    private Long id;
    private Long userId;
    private String companyName;
    private String rfc;
    private String phone;
    private String mobilePhone;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String licenseNumber;
    private LocalDate licenseExpiryDate;
    private BigDecimal commissionRate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime deletedAt;
    
    /**
     * Verifica si la licencia está vigente
     */
    public boolean isLicenseValid() {
        return this.licenseExpiryDate != null && 
               this.licenseExpiryDate.isAfter(LocalDate.now());
    }
    
    /**
     * Verifica si el broker está activo
     */
    public boolean isActive() {
        return this.deletedAt == null;
    }
    
    /**
     * Soft delete del broker
     */
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}
