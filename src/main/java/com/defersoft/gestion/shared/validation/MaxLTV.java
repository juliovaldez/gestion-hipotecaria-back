package com.defersoft.gestion.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = MaxLTVValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MaxLTV {
    String message() default "El monto del crédito excede el porcentaje máximo permitido sobre el valor del inmueble";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    double maxLTV() default 0.80;
    String propertyValueField() default "desiredPropertyValue";
    String loanAmountField() default "desiredLoanAmount";
    String downPaymentField() default "downPaymentAmount";
}

class MaxLTVValidator implements ConstraintValidator<MaxLTV, Object> {
    private double maxLTV;
    private String propertyValueField;
    private String loanAmountField;
    private String downPaymentField;

    @Override
    public void initialize(MaxLTV constraintAnnotation) {
        this.maxLTV = constraintAnnotation.maxLTV();
        this.propertyValueField = constraintAnnotation.propertyValueField();
        this.loanAmountField = constraintAnnotation.loanAmountField();
        this.downPaymentField = constraintAnnotation.downPaymentField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;
        try {
            java.lang.reflect.Method pv = value.getClass().getMethod("get" + capitalize(propertyValueField));
            java.lang.reflect.Method dp = value.getClass().getMethod("get" + capitalize(downPaymentField));
            Object pvVal = pv.invoke(value);
            Object dpVal = dp.invoke(value);
            if (pvVal == null) return true;
            Double propertyValue = ((Number) pvVal).doubleValue();
            Double downPayment = dpVal != null ? ((Number) dpVal).doubleValue() : 0.0;
            if (propertyValue == 0) return true;
            double ltv = (propertyValue - downPayment) / propertyValue;
            return ltv <= maxLTV;
        } catch (Exception e) {
            return true;
        }
    }
    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
