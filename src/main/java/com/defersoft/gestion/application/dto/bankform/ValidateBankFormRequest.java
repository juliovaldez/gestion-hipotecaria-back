package com.defersoft.gestion.application.dto.bankform;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request para validar un formato bancario generado
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateBankFormRequest {

    @NotNull(message = "formId es requerido")
    private Long formId;

    /**
     * true = Aprobar, false = Rechazar
     */
    @NotNull(message = "approved es requerido")
    private Boolean approved;

    /**
     * Notas de validación (obligatorio si se rechaza)
     */
    private String notes;
}
