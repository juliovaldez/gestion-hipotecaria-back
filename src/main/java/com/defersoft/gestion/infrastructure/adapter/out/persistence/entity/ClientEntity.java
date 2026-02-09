package com.defersoft.gestion.infrastructure.adapter.out.persistence.entity;

import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.model.EmploymentType;
import com.defersoft.gestion.domain.model.MaritalStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "clients")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;
    
    @Column(name = "broker_id", nullable = false)
    private Long brokerId;
    
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    
    @Column(name = "second_last_name", length = 100)
    private String secondLastName;
    
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    
    @Column(nullable = false, unique = true, length = 18)
    private String curp;
    
    @Column(nullable = false, unique = true, length = 13)
    private String rfc;
    
    @Column(nullable = false, length = 20)
    private String phone;
    
    @Column(name = "mobile_phone", length = 20)
    private String mobilePhone;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "marital_status", nullable = false)
    private MaritalStatus maritalStatus;
    
    @Column(name = "current_address", nullable = false, columnDefinition = "TEXT")
    private String currentAddress;
    
    @Column(name = "current_city", nullable = false, length = 100)
    private String currentCity;
    
    @Column(name = "current_state", nullable = false, length = 100)
    private String currentState;
    
    @Column(name = "current_postal_code", nullable = false, length = 10)
    private String currentPostalCode;
    
    @Column(name = "years_at_current_address")
    private Integer yearsAtCurrentAddress;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false)
    private EmploymentType employmentType;
    
    @Column(name = "employer_name")
    private String employerName;
    
    @Column(name = "job_title", length = 100)
    private String jobTitle;
    
    @Column(name = "years_employed")
    private Integer yearsEmployed;
    
    @Column(name = "monthly_income", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyIncome;
    
    @Column(name = "additional_income", precision = 15, scale = 2)
    private BigDecimal additionalIncome;
    
    @Column(name = "has_existing_mortgage")
    private Boolean hasExistingMortgage;
    
    @Column(name = "existing_mortgage_balance", precision = 15, scale = 2)
    private BigDecimal existingMortgageBalance;
    
    @Column(name = "has_car_loan")
    private Boolean hasCarLoan;
    
    @Column(name = "car_loan_balance", precision = 15, scale = 2)
    private BigDecimal carLoanBalance;
    
    @Column(name = "has_credit_cards")
    private Boolean hasCreditCards;
    
    @Column(name = "credit_card_debt", precision = 15, scale = 2)
    private BigDecimal creditCardDebt;
    
    @Column(name = "other_debts", precision = 15, scale = 2)
    private BigDecimal otherDebts;
    
    @Column(name = "desired_property_value", precision = 15, scale = 2)
    private BigDecimal desiredPropertyValue;
    
    @Column(name = "desired_loan_amount", precision = 15, scale = 2)
    private BigDecimal desiredLoanAmount;
    
    @Column(name = "down_payment_amount", precision = 15, scale = 2)
    private BigDecimal downPaymentAmount;
    
    @Column(name = "desired_loan_term_years")
    private Integer desiredLoanTermYears;
    
    @Column(name = "property_type", length = 50)
    private String propertyType;
    
    @Column(name = "property_use", length = 50)
    private String propertyUse;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClientStage stage;
    
    @Column(name = "stage_updated_at")
    private LocalDateTime stageUpdatedAt;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @CreatedBy
    @Column(name = "created_by")
    private Long createdBy;
    
    @LastModifiedBy
    @Column(name = "updated_by")
    private Long updatedBy;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
