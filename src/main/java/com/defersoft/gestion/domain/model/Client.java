package com.defersoft.gestion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad de dominio: Cliente.
 * 
 * Representa a un cliente que solicita un crédito hipotecario.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    
    private Long id;
    private Long userId;
    private Long brokerId;
    
    // Información personal
    private String firstName;
    private String lastName;
    private String secondLastName;
    private LocalDate dateOfBirth;
    private String curp;
    private String rfc;
    private String phone;
    private String mobilePhone;
    private MaritalStatus maritalStatus;
    
    // Dirección actual
    private String currentAddress;
    private String currentCity;
    private String currentState;
    private String currentPostalCode;
    private Integer yearsAtCurrentAddress;
    
    // Información laboral
    private EmploymentType employmentType;
    private String employerName;
    private String jobTitle;
    private Integer yearsEmployed;
    private BigDecimal monthlyIncome;
    private BigDecimal additionalIncome;
    
    // Información crediticia
    private Boolean hasExistingMortgage;
    private BigDecimal existingMortgageBalance;
    private Boolean hasCarLoan;
    private BigDecimal carLoanBalance;
    private Boolean hasCreditCards;
    private BigDecimal creditCardDebt;
    private BigDecimal otherDebts;
    
    // Información de la propiedad deseada
    private BigDecimal desiredPropertyValue;
    private BigDecimal desiredLoanAmount;
    private BigDecimal downPaymentAmount;
    private Integer desiredLoanTermYears;
    private String propertyType;
    private String propertyUse;
    
    // Estado del proceso
    private ClientStage stage;
    private LocalDateTime stageUpdatedAt;
    
    // Notas
    private String notes;
    
    // Auditoría
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime deletedAt;
    
    /**
     * Obtiene el nombre completo del cliente
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        fullName.append(firstName).append(" ").append(lastName);
        if (secondLastName != null && !secondLastName.isEmpty()) {
            fullName.append(" ").append(secondLastName);
        }
        return fullName.toString();
    }
    
    /**
     * Calcula el ingreso total mensual
     */
    public BigDecimal getTotalMonthlyIncome() {
        BigDecimal total = monthlyIncome != null ? monthlyIncome : BigDecimal.ZERO;
        if (additionalIncome != null) {
            total = total.add(additionalIncome);
        }
        return total;
    }
    
    /**
     * Calcula la deuda total
     */
    public BigDecimal getTotalDebt() {
        BigDecimal total = BigDecimal.ZERO;
        
        if (Boolean.TRUE.equals(hasExistingMortgage) && existingMortgageBalance != null) {
            total = total.add(existingMortgageBalance);
        }
        if (Boolean.TRUE.equals(hasCarLoan) && carLoanBalance != null) {
            total = total.add(carLoanBalance);
        }
        if (Boolean.TRUE.equals(hasCreditCards) && creditCardDebt != null) {
            total = total.add(creditCardDebt);
        }
        if (otherDebts != null) {
            total = total.add(otherDebts);
        }
        
        return total;
    }
    
    /**
     * Cambia el stage del cliente
     */
    public void changeStage(ClientStage newStage) {
        this.stage = newStage;
        this.stageUpdatedAt = LocalDateTime.now();
    }
    
    /**
     * Verifica si el perfil está completo
     */
    public boolean isProfileComplete() {
        return this.stage != null && 
               !ClientStage.FIRST_CALL.equals(this.stage);
    }
    
    /**
     * Verifica si el cliente está activo
     */
    public boolean isActive() {
        return this.deletedAt == null;
    }
    
    /**
     * Soft delete del cliente
     */
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}
