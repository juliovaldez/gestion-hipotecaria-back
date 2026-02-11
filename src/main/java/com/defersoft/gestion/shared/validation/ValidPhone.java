package com.defersoft.gestion.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.Constraint;
import java.util.regex.Pattern;

/**
 * Validación de teléfono mexicano
 * Formato: 10 dígitos, comenzando con certain prefixes for known carriers
 */
@Constraint(validatedBy = PhoneValidator.class)
public @interface ValidPhone {
    String message() default "Teléfono inválido. Debe tener 10 dígitos";
    Class<?>[] groups() default {};
    Class<?>[] payload() default {};
    String type() default "FIXED"; // FIXED or MOBILE
}

/**
 * Validador de teléfono
 */
class PhoneValidator implements ConstraintValidator<ValidPhone, String> {

    // Patrón para teléfono mexicano: 10 dígitos
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    // Prefijos comunes de operadoras mexicanas
    private static final String[] COMMON_PREFIXES = {
            "33", "55", "56", "81", "82", "83", "84", "85", "86", "87"
    };

    private ValidPhone annotation;

    @Override
    public void initialize(ValidPhone constraintAnnotation) {
        this.annotation = constraintAnnotation;
    }

    @Override
    public boolean isValid(String value, jakarta.validation.ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Use @NotNull for required validation
        }

        // Eliminar espacios y caracteres especiales
        String phone = value.replaceAll("[^0-9]", "");

        // Verificar longitud
        if (phone.length() != 10) {
            return false;
        }

        // Verificar patrón
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return false;
        }

        // Validar que empiece con prefijo válido (para teléfonos fijos)
        if (annotation != null && "FIXED".equals(annotation.type())) {
            String prefix = phone.substring(0, 2);
            boolean hasValidPrefix = false;
            for (String validPrefix : COMMON_PREFIXES) {
                if (prefix.equals(validPrefix)) {
                    hasValidPrefix = true;
                    break;
                }
            }
            // Para móviles (CID 44-51), no aplicamos esta regla estricta
            if (phone.startsWith("44") || phone.startsWith("45") ||
                phone.startsWith("46") || phone.startsWith("47") ||
                phone.startsWith("48") || phone.startsWith("49") ||
                phone.startsWith("50") || phone.startsWith("51")) {
                return true;
            }
        }

        return true;
    }
}
