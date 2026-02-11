package com.defersoft.gestion.shared.validation;

import jakarta.validation.Constraint;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Validación de LTV (Loan to Value)
 * Regla de negocio: LTV máximo 80-90% según banco
 */
@Constraint(validatedBy = MaxLTVValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@jakarta.validation.Constraint(target = {ElementType.TYPE})
public @interface MaxLTV {
    String message() default "El monto del crédito excede el porcentaje máximo permitido sobre el valor del inmueble";
    Class<?>[] groups() default {};
    Class<? extends jakarta.validation.Payload>[] payload() default {};
    double maxLTV() default 0.80; // 80% máximo
    String propertyValueField() default "desiredPropertyValue";
    String loanAmountField() default "desiredLoanAmount";
    String downPaymentField() default "downPaymentAmount";
}
