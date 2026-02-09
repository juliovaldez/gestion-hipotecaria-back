package com.defersoft.gestion.application.dto.client;

import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.model.EmploymentType;
import com.defersoft.gestion.domain.model.MaritalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String secondLastName;
    @NotNull private LocalDate dateOfBirth;
    @NotBlank private String curp;
    @NotBlank private String rfc;
    @NotBlank private String phone;
    private String mobilePhone;
    @NotNull private MaritalStatus maritalStatus;
    @NotBlank private String currentAddress;
    @NotBlank private String currentCity;
    @NotBlank private String currentState;
    @NotBlank private String currentPostalCode;
    private Integer yearsAtCurrentAddress;
    @NotNull private EmploymentType employmentType;
    private String employerName;
    private String jobTitle;
    private Integer yearsEmployed;
    @NotNull private BigDecimal monthlyIncome;
    private BigDecimal additionalIncome;
    private Boolean hasExistingMortgage;
    private BigDecimal existingMortgageBalance;
    private Boolean hasCarLoan;
    private BigDecimal carLoanBalance;
    private Boolean hasCreditCards;
    private BigDecimal creditCardDebt;
    private BigDecimal otherDebts;
    private BigDecimal desiredPropertyValue;
    private BigDecimal desiredLoanAmount;
    private BigDecimal downPaymentAmount;
    private Integer desiredLoanTermYears;
    private String propertyType;
    private String propertyUse;
    private String notes;
}
