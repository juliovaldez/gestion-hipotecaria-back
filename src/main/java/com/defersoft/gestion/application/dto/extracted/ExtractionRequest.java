package com.defersoft.gestion.application.dto.extracted;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request para iniciar extracción de datos de un documento
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractionRequest {

    @NotNull(message = "documentId es requerido")
    private Long documentId;

    @NotNull(message = "clientId es requerido")
    private Long clientId;

    @NotNull(message = "extractionType es requerido")
    private ExtractionTypeRequest extractionType;

    private Boolean forceReprocess = false;

    /**
     * Indica si se debe validar contra el perfil del cliente
     */
    private Boolean validateAgainstProfile = true;

    public enum ExtractionTypeRequest {
        INE_FRONT,
        INE_BACK,
        PROOF_OF_INCOME,
        BANK_STATEMENT,
        PROOF_OF_ADDRESS,
        TAX_RETURN,
        EMPLOYMENT_LETTER,
        BIRTH_CERTIFICATE,
        MARRIAGE_CERTIFICATE,
        CURP,
        RFC
    }
}
