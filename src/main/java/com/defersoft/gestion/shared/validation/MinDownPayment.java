package com.defersoft.gestion.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.math.BigDecimal;

@Constraint(validatedBy = MinDownPaymentValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MinDownPayment {
    String message() default "El enganche debe ser al menos el 20% del valor del inmueble";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    double minPercentage() default 0.20;
    String propertyValueField() default "desiredPropertyValue";
    String downPaymentField() default "downPaymentAmount";
}

class MinDownPaymentValidator implements ConstraintValidator<MinDownPayment, Object> {
    private double minPercentage;
    private String propertyValueField;
    private String downPaymentField;

    @Override
    public void initialize(MinDownPayment constraintAnnotation) {
        this.minPercentage = constraintAnnotation.minPercentage();
        this.propertyValueField = constraintAnnotation.propertyValueField();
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
            if (pvVal == null || dpVal == null) return true;
            BigDecimal propertyValue = (BigDecimal) pvVal;
            BigDecimal downPayment = (BigDecimal) dpVal;
            if (propertyValue.compareTo(BigDecimal.ZERO) == 0) return true;
            BigDecimal minRequired = propertyValue.multiply(BigDecimal.valueOf(minPercentage));
            return downPayment.compareTo(minRequired) >= 0;
        } catch (Exception e) {
            return true;
        }
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
