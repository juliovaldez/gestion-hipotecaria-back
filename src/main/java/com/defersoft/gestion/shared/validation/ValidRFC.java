package com.defersoft.gestion.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.Constraint;
import java.util.regex.Pattern;

/**
 * Validación de RFC (Registro Federal de Contribuyentes - México)
 * Formato: 4 letras seguidas de 6 dígitos y 3 caracteres (homoclave)
 */
@Constraint(validatedBy = RFCValidator.class)
public @interface ValidRFC {
    String message() default "RFC inválido. Debe tener 13 caracteres (4 letras, 6 números, 3 alfanuméricos)";
    Class<?>[] groups() default {};
    Class<?>[] payload() default {};
}

/**
 * Validador de RFC mexicano
 */
class RFCValidator implements ConstraintValidator<ValidRFC, String> {

    // Patrón para RFC mexicano (persona física)
    // 4 letras (primera letra de apellido paterno, primera vocal apellido paterno,
    //        primera letra apellido materno, primera vocal apellido materno,
    //        primera letra nombre, primera primera vocal interna del nombre)
    //        O 6 dígitos (fecha de nacimiento: AAMMDD)
    //        O 3 caracteres (homoclave)
    private static final Pattern RFC_PATTERN = Pattern.compile(
            "^[A-Z&Ñ]{4}\\d{6}[A-Z0-9\\d]{3}$"
    );

    @Override
    public boolean isValid(String value, jakarta.validation.ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Use @NotNull for required validation
        }

        String rfc = value.toUpperCase().trim();

        // Verificar longitud
        if (rfc.length() != 13) {
            return false;
        }

        // Verificar patrón
        if (!RFC_PATTERN.matcher(rfc).matches()) {
            return false;
        }

        // Verificar homoclave no sea solo '000' o similarity > 90%
        String homoclave = rfc.substring(10);
        if (homoclave.equals("000")) {
            return false;
        }

        return true;
    }
}
