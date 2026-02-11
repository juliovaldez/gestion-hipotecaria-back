package com.defersoft.gestion.application.dto.client;

import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.model.EmploymentType;
import com.defersoft.gestion.domain.model.MaritalStatus;
import com.defersoft.gestion.shared.validation.ValidCURP;
import com.defersoft.gestion.shared.validation.ValidDateOfBirth;
import com.defersoft.gestion.shared.validation.ValidRFC;
import com.defersoft.gestion.shared.validation.MaxLTV;
import com.defersoft.gestion.shared.validation.MinDownPayment;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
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
@MaxLTV(propertyValueField = "desiredPropertyValue", loanAmountField = "desiredLoanAmount", downPaymentField = "downPaymentAmount")
@MinDownPayment(propertyValueField = "desiredPropertyValue", downPaymentField = "downPaymentAmount")
public class ClientRequest {
    @NotBlank @JsonAlias("first_name") private String firstName;
    @NotBlank @JsonAlias("last_name") private String lastName;
    @JsonAlias("second_last_name") private String secondLastName;

    @NotNull @JsonAlias("date_of_birth")
    @ValidDateOfBirth(minAge = 18, maxAgeAtCreditEnd = 75)
    private LocalDate dateOfBirth;

    @NotBlank @ValidCURP
    @JsonAlias("curp") private String curp;

    @NotBlank @ValidRFC
    @JsonAlias("rfc") private String rfc;

    @NotBlank private String phone;
    private String mobilePhone;

    @NotNull @JsonAlias("marital_status") private MaritalStatus maritalStatus;

    @NotBlank @JsonAlias("current_address") private String currentAddress;
    @NotBlank @JsonAlias("current_city") private String currentCity;
    @NotBlank @JsonAlias("current_state") private String currentState;

    @NotBlank @Pattern(regexp = "\\d{5}", message = "Código postal debe tener 5 dígitos")
    @JsonAlias("current_postal_code") private String currentPostalCode;

    @JsonAlias("years_at_current_address") private Integer yearsAtCurrentAddress;

    @NotNull @JsonAlias("employment_type") private EmploymentType employmentType;
    @JsonAlias("employer_name") private String employerName;
    @JsonAlias("job_title") private String jobTitle;
    @JsonAlias("years_employed") private Integer yearsEmployed;

    @NotNull @Positive @JsonAlias("monthly_income") private BigDecimal monthlyIncome;
    @JsonAlias("additional_income") private BigDecimal additionalIncome;

    @JsonAlias("has_existing_mortgage") private Boolean hasExistingMortgage;
    @JsonAlias("existing_mortgage_balance") private BigDecimal existingMortgageBalance;
    @JsonAlias("has_car_loan") private Boolean hasCarLoan;
    @JsonAlias("car_loan_balance") private BigDecimal carLoanBalance;
    @JsonAlias("has_credit_cards") private Boolean hasCreditCards;
    @JsonAlias("credit_card_debt") private BigDecimal creditCardDebt;
    @JsonAlias("other_debts") private BigDecimal otherDebts;

    @NotNull @Positive @JsonAlias("desired_property_value") private BigDecimal desiredPropertyValue;

    @NotNull @Positive @JsonAlias("desired_loan_amount") private BigDecimal desiredLoanAmount;

    @Positive @JsonAlias("down_payment_amount")
    private BigDecimal downPaymentAmount;

    @NotNull @Positive @Max(30)
    @JsonAlias("desired_loan_term_years") private Integer desiredLoanTermYears;

    @JsonAlias("property_type") private String propertyType;
    @JsonAlias("property_use") private String propertyUse;

    @Email(message = "Email inválido")
    @JsonAlias("email") private String email;

    private String notes;
}
