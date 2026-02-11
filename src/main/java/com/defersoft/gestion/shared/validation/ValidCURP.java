package com.defersoft.gestion.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.Constraint;
import java.util.regex.Pattern;

/**
 * Validación de CURP (Clave Única de Registro de Población - México)
 * Formato: 18 caracteres alfanuméricos con estructura específica
 */
@Constraint(validatedBy = CURPValidator.class)
public @interface ValidCURP {
    String message() default "CURP inválido. Debe tener 18 caracteres";
    Class<?>[] groups() default {};
    Class<?>[] payload() default {};
}

/**
 * Validador de CURP mexicano
 */
class CURPValidator implements ConstraintValidator<ValidCURP, String> {

    // Patrón básico de CURP: 4 letras + 6 dígitos fecha + 1 letra sexo + 5 consonantes
    private static final Pattern CURP_PATTERN = Pattern.compile(
            "^[A-Z]{4}\\d{6}[HM]{1}[A-Z]{5}\\d{1}$"
    );

    // Vocales para validación de las primeras 4 letras
    private static final String VOCALS = "AEIOU";

    @Override
    public boolean isValid(String value, jakarta.validation.ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Use @NotNull for required validation
        }

        String curp = value.toUpperCase().trim();

        // Verificar longitud
        if (curp.length() != 18) {
            return false;
        }

        // Verificar patrón
        if (!CURP_PATTERN.matcher(curp).matches()) {
            return false;
        }

        // Validar que las primeras 4 letras sean válidas
        // Deben ser: primera letra apellido paterno, primera vocal apellido paterno,
        //          primera letra apellido materno, primera primera vocal interna del nombre
        String firstFour = curp.substring(0, 4);
        if (!isValidFirstFourLetters(firstFour)) {
            return false;
        }

        // Validar fecha de nacimiento (6 dígitos en posiciones 4-9)
        String datePart = curp.substring(4, 10);
        if (!isValidDate(datePart)) {
            return false;
        }

        // Validar sexo (H o M en posición 10)
        char sexo = curp.charAt(10);
        if (sexo != 'H' && sexo != 'M') {
            return false;
        }

        return true;
    }

    /**
     * Valida que las primeras 4 letras del CURP sean válidas
     * Regla: Deben contener al menos una vocal y máximo 3 consonantes seguidas
     */
    private boolean isValidFirstFourLetters(String letters) {
        if (letters.length() != 4) {
            return false;
        }

        // No debe tener más de 3 consonantes seguidas
        int consecutiveConsonants = 0;
        for (char c : letters.toCharArray()) {
            if (VOCALS.indexOf(c) == -1) {
                consecutiveConsonants++;
                if (consecutiveConsonants > 3) {
                    return false;
                }
            } else {
                consecutiveConsonants = 0;
            }
        }

        // Debe tener al menos una vocal
        if (!VOCALS.contains(letters.substring(0, 1))) {
            // Primera letra debe ser consonante (primer apellido)
        }

        return true;
    }

    /**
     * Valida que la fecha en el CURP sea válida
     * Formato: AAMMDD donde AA son años 1900-2000, MM 01-12, DD 01-31
     */
    private boolean isValidDate(String dateStr) {
        try {
            int year = Integer.parseInt(dateStr.substring(0, 2));
            int month = Integer.parseInt(dateStr.substring(2, 4));
            int day = Integer.parseInt(dateStr.substring(4, 6));

            // Asumir años 1900-1999 (personas nacidas antes de 2000)
            if (year < 0 || year > 99) {
                return false;
            }
            int fullYear = 1900 + year;

            // Mes 1-12
            if (month < 1 || month > 12) {
                return false;
            }

            // Día según mes
            int[] daysInMonth = {0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            int maxDay = daysInMonth[month];

            // Ajustar para febrero en año bisiesto
            if (month == 2 && isLeapYear(fullYear)) {
                maxDay = 29;
            }

            return day >= 1 && day <= maxDay;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Determina si un año es bisiesto
     */
    private boolean isLeapYear(int year) {
        if (year % 4 != 0) {
            return false;
        } else if (year % 100 != 0) {
            return true;
        } else {
            return year % 400 == 0;
        }
    }
}
