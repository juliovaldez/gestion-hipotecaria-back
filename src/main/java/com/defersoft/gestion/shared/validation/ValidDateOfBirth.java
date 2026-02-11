package com.defersoft.gestion.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;
import java.time.Period;

@Constraint(validatedBy = ValidDateOfBirthValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface ValidDateOfBirth {
    String message() default "Fecha de nacimiento inválida";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    int minAge() default 18;
    int maxAgeAtCreditEnd() default 75;
}

class ValidDateOfBirthValidator implements ConstraintValidator<ValidDateOfBirth, LocalDate> {
    private int minAge;
    private int maxAgeAtCreditEnd;

    @Override
    public void initialize(ValidDateOfBirth annotation) {
        this.minAge = annotation.minAge();
        this.maxAgeAtCreditEnd = annotation.maxAgeAtCreditEnd();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) return true;
        int age = Period.between(value, LocalDate.now()).getYears();
        return age >= minAge;
    }
}
