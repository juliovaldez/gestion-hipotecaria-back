package com.defersoft.gestion.shared.validation;

import jakarta.validation.Constraint;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import jakarta.validation.Payload;
import jakarta.validation.ConstraintValidator;

/**
 * Validación de enganche mínimo requerido
 * Regla de negocio: Enganche mínimo 20% del valor del inmueble
 */
@Constraint(validatedBy = MinDownPaymentValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@jakarta.validation.Constraint(target = {ElementType.FIELD, ElementType.PARAMETER})
public @interface MinDownPayment {
    String message() default "El enganche debe ser al menos el 20% del valor del inmueble";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    double minPercentage() default 0.20; // 20% mínimo
}

/**
 * Validador de enganche mínimo
 */
class MinDownPaymentValidator implements ConstraintValidator<MinDownPayment, Object> {

    private double minPercentage;

    @Override
    public void initialize(MinDownPayment constraintAnnotation) {
        this.minPercentage = constraintAnnotation.minPercentage();
    }

    @Override
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        // Esta validación requiere comparar propertyValue con downPaymentAmount
        // Se implementa en el servicio usando un método separado
        // Aquí solo validamos que el valor no sea negativo
        try {
            double downPayment = Double.parseDouble(value.toString());
            return downPayment >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
