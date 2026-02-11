package com.defersoft.gestion.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.Constraint;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import jakarta.validation.Payload;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.Beans;

/**
 * Validador de LTV
 * Calcula Loan to Value Ratio = (Valor Inmueble - Enganche) / Valor Inmueble
 */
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
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        try {
            // Usar BeanUtils para obtener valores del objeto
            Object bean = context
                    .getConstraintDescriptorProperties()
                    .get("validatedBean");

            if (bean == null) {
                return true;
            }

            // Obtener valores de los campos usando reflexión
            Double propertyValue = (Double) BeanUtils.getPropertyDescriptor(bean, propertyValueField)
                    .getReadMethod()
                    .invoke(bean);

            Double downPayment = (Double) BeanUtils.getPropertyDescriptor(bean, downPaymentField)
                    .getReadMethod()
                    .invoke(bean);

            // Calcular LTV
            if (propertyValue == null || propertyValue == 0) {
                return true; // No se puede validar si no hay valor
            }

            double loanAmount = downPayment != null ? propertyValue - downPayment : propertyValue;
            double ltv = loanAmount / propertyValue;

            // LTV no debe exceder el máximo
            if (ltv > maxLTV) {
                return false;
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
