package com.defersoft.gestion.application.dto.client;

import com.fasterxml.jackson.annotation.JsonAlias;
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
    @NotBlank @JsonAlias("first_name") private String firstName;
    @NotBlank @JsonAlias("last_name") private String lastName;
    @JsonAlias("second_last_name") private String secondLastName;
    @NotNull @JsonAlias("date_of_birth") private LocalDate dateOfBirth;
    @NotBlank private String curp;
    @NotBlank private String rfc;
    @NotBlank private String phone;
    @JsonAlias("mobile_phone") private String mobilePhone;
    @NotNull @JsonAlias("marital_status") private MaritalStatus maritalStatus;
    @NotBlank @JsonAlias("current_address") private String currentAddress;
    @NotBlank @JsonAlias("current_city") private String currentCity;
    @NotBlank @JsonAlias("current_state") private String currentState;
    @NotBlank @JsonAlias("current_postal_code") private String currentPostalCode;
    @JsonAlias("years_at_current_address") private Integer yearsAtCurrentAddress;
    @NotNull @JsonAlias("employment_type") private EmploymentType employmentType;
    @JsonAlias("employer_name") private String employerName;
    @JsonAlias("job_title") private String jobTitle;
    @JsonAlias("years_employed") private Integer yearsEmployed;
    @NotNull @JsonAlias("monthly_income") private BigDecimal monthlyIncome;
    @JsonAlias("additional_income") private BigDecimal additionalIncome;
    @JsonAlias("has_existing_mortgage") private Boolean hasExistingMortgage;
    @JsonAlias("existing_mortgage_balance") private BigDecimal existingMortgageBalance;
    @JsonAlias("has_car_loan") private Boolean hasCarLoan;
    @JsonAlias("car_loan_balance") private BigDecimal carLoanBalance;
    @JsonAlias("has_credit_cards") private Boolean hasCreditCards;
    @JsonAlias("credit_card_debt") private BigDecimal creditCardDebt;
    @JsonAlias("other_debts") private BigDecimal otherDebts;
    @JsonAlias("desired_property_value") private BigDecimal desiredPropertyValue;
    @JsonAlias("desired_loan_amount") private BigDecimal desiredLoanAmount;
    @JsonAlias("down_payment_amount") private BigDecimal downPaymentAmount;
    @JsonAlias("desired_loan_term_years") private Integer desiredLoanTermYears;
    @JsonAlias("property_type") private String propertyType;
    @JsonAlias("property_use") private String propertyUse;
    private String notes;
}
