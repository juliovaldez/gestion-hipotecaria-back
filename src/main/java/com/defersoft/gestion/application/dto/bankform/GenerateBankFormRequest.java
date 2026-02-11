package com.defersoft.gestion.application.dto.bankform;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request para generar formatos bancarios
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateBankFormRequest {

    @NotNull(message = "clientId es requerido")
    private Long clientId;

    @NotNull(message = "bankCode es requerido")
    private BankCodeRequest bankCode;

    /**
     * Tipos de formato a generar (null = todos los del banco)
     */
    private List<FormTypeRequest> formTypes;

    /**
     * Indica si se debe regenerar incluso si ya existe
     */
    private Boolean regenerate = false;

    /**
     * Opciones adicionales de generación
     */
    private GenerationOptions options;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationOptions {
        /**
         * Indica si se debe validar la completitud antes de generar
         */
        private Boolean validateCompleteness = true;

        /**
         * Nivel de detalle del mapeo (BASIC, DETAILED, FULL)
         */
        private String mappingLevel = "FULL";

        /**
         * Indica si se debe incluir el reporte ejecutivo
         */
        private Boolean includeExecutiveSummary = false;

        /**
         * Notas para la generación
         */
        private String notes;
    }

    public enum BankCodeRequest {
        HSBC,
        SANTANDER,
        SCOTIABANK,
        BANORTE,
        BANAMEX,
        BANREGIO
    }

    public enum FormTypeRequest {
        HSBC_CREDITO_HIPOTECARIO,
        HSBC_CARTA_SELECCION_PRODUCTOS,
        HSBC_DESCRIPCION_OCUPACION,
        HSBC_COTIZACION_IMSS,
        HSBC_VISOR_LABORAL,
        SANTANDER_SOLICITUD_DIGITAL,
        SANTANDER_ANEXO_B,
        SANTANDER_CARTA_INGRESOS,
        SCOTIABANK_SOLICITUD_PRINCIPAL,
        SCOTIABANK_ANEXO_B
    }
}
