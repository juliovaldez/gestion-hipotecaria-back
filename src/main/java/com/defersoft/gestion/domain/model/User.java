package com.defersoft.gestion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad de dominio: Usuario del sistema.
 * 
 * Representa a cualquier usuario del sistema (Broker, Cliente, Administrador).
 * Esta es una entidad de dominio pura sin dependencias de infraestructura.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    private Long id;
    private String email;
    private String passwordHash;
    private UserType userType;
    private UserStatus status;
    private Boolean emailVerified;
    private LocalDateTime emailVerifiedAt;
    private LocalDateTime lastLoginAt;
    private Integer failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime deletedAt;
    
    /**
     * Verifica si el usuario está activo
     */
    public boolean isActive() {
        return UserStatus.ACTIVE.equals(this.status) && this.deletedAt == null;
    }
    
    /**
     * Verifica si la cuenta está bloqueada
     */
    public boolean isLocked() {
        return this.lockedUntil != null && this.lockedUntil.isAfter(LocalDateTime.now());
    }
    
    /**
     * Verifica si el email está verificado
     */
    public boolean isEmailVerified() {
        return Boolean.TRUE.equals(this.emailVerified);
    }
    
    /**
     * Incrementa el contador de intentos fallidos de login
     */
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts = (this.failedLoginAttempts == null ? 0 : this.failedLoginAttempts) + 1;
        
        // Bloquear cuenta después de 5 intentos fallidos por 30 minutos
        if (this.failedLoginAttempts >= 5) {
            this.lockedUntil = LocalDateTime.now().plusMinutes(30);
        }
    }
    
    /**
     * Resetea el contador de intentos fallidos después de un login exitoso
     */
    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
        this.lastLoginAt = LocalDateTime.now();
    }
    
    /**
     * Marca el email como verificado
     */
    public void verifyEmail() {
        this.emailVerified = true;
        this.emailVerifiedAt = LocalDateTime.now();
    }
    
    /**
     * Soft delete del usuario
     */
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
        this.status = UserStatus.INACTIVE;
    }
}
