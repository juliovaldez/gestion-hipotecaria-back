package com.defersoft.gestion.application.dto.client;

import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.model.EmploymentType;
import com.defersoft.gestion.domain.model.MaritalStatus;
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
public class ClientResponse {
    private Long id;
    private Long userId;
    private Long brokerId;
    private String email;
    private String firstName;
    private String lastName;
    private String secondLastName;
    private LocalDate dateOfBirth;
    private String curp;
    private String rfc;
    private String phone;
    private String mobilePhone;
    private MaritalStatus maritalStatus;
    private String currentAddress;
    private String currentCity;
    private String currentState;
    private String currentPostalCode;
    private EmploymentType employmentType;
    private BigDecimal monthlyIncome;
    private BigDecimal additionalIncome;
    private BigDecimal desiredPropertyValue;
    private BigDecimal desiredLoanAmount;
    private ClientStage stage;
    private String notes;
}
