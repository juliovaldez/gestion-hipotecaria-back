package com.defersoft.gestion.application.dto.bankform;

import com.defersoft.gestion.domain.model.BankForm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Respuesta con información de formato bancario generado
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankFormResponse {

    private Long id;
    private Long clientId;
    private BankForm.BankCode bankCode;
    private BankForm.FormType formType;
    private String formName;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private Integer completionPercentage;
    private Integer totalFields;
    private Integer filledFields;
    private Integer missingFields;
    private BankForm.FormStatus formStatus;
    private Long validatedBy;
    private LocalDateTime validatedAt;
    private String validationNotes;
    private Integer version;
    private Boolean isOutdated;
    private LocalDateTime generatedAt;
    private LocalDateTime createdAt;

    /**
     * Información para UI
     */
    private String bankDisplayName;
    private String formDisplayName;
    private String statusDisplayName;
    private String statusColor;

    public static BankFormResponse fromEntity(BankForm bankForm) {
        BankFormResponse response = BankFormResponse.builder()
                .id(bankForm.getId())
                .clientId(bankForm.getClientId())
                .bankCode(bankForm.getBankCode())
                .formType(bankForm.getFormType())
                .formName(bankForm.getFormName())
                .fileName(bankForm.getFileName())
                .fileUrl(bankForm.getFileUrl())
                .fileSize(bankForm.getFileSize())
                .completionPercentage(bankForm.getCompletionPercentage())
                .totalFields(bankForm.getTotalFields())
                .filledFields(bankForm.getFilledFields())
                .missingFields(bankForm.getMissingFields())
                .formStatus(bankForm.getFormStatus())
                .validatedBy(bankForm.getValidatedBy())
                .validatedAt(bankForm.getValidatedAt())
                .validationNotes(bankForm.getValidationNotes())
                .version(bankForm.getVersion())
                .isOutdated(bankForm.getIsOutdated())
                .generatedAt(bankForm.getGeneratedAt())
                .createdAt(bankForm.getCreatedAt())
                .build();

        // Set display names
        response.setBankDisplayName(getBankDisplayName(bankForm.getBankCode()));
        response.setFormDisplayName(getFormDisplayName(bankForm.getFormType()));
        response.setStatusDisplayName(getStatusDisplayName(bankForm.getFormStatus()));
        response.setStatusColor(getStatusColor(bankForm.getFormStatus()));

        return response;
    }

    private static String getBankDisplayName(BankForm.BankCode bankCode) {
        if (bankCode == null) return "Desconocido";
        switch (bankCode) {
            case HSBC: return "HSBC";
            case SANTANDER: return "Santander";
            case SCOTIABANK: return "Scotiabank";
            case BANORTE: return "Banorte";
            case BANAMEX: return "Banamex";
            case BANREGIO: return "Banregío";
            default: return bankCode.name();
        }
    }

    private static String getFormDisplayName(BankForm.FormType formType) {
        if (formType == null) return "Desconocido";
        switch (formType) {
            case HSBC_CREDITO_HIPOTECARIO:
                return "Solicitud de Crédito Hipotecario";
            case HSBC_CARTA_SELECCION_PRODUCTOS:
                return "Carta de Selección de Productos";
            case HSBC_DESCRIPCION_OCUPACION:
                return "Descripción de Ocupación";
            case HSBC_COTIZACION_IMSS:
                return "Autorización Cotización IMSS";
            case HSBC_VISOR_LABORAL:
                return "Autorización Visor Laboral";
            case SANTANDER_SOLICITUD_DIGITAL:
                return "Solicitud Digital";
            case SANTANDER_ANEXO_B:
                return "Anexo B";
            case SANTANDER_CARTA_INGRESOS:
                return "Carta de Ingresos";
            case SCOTIABANK_SOLICITUD_PRINCIPAL:
                return "Solicitud Principal";
            case SCOTIABANK_ANEXO_B:
                return "Anexo B";
            default:
                return formType.name().replace("_", " ");
        }
    }

    private static String getStatusDisplayName(BankForm.FormStatus status) {
        if (status == null) return "Desconocido";
        switch (status) {
            case GENERATING: return "Generando";
            case GENERATED: return "Generado";
            case VALIDATED: return "Validado";
            case REJECTED: return "Rechazado";
            case OUTDATED: return "Desactualizado";
            case GENERATION_FAILED: return "Falló";
            default: return status.name();
        }
    }

    private static String getStatusColor(BankForm.FormStatus status) {
        if (status == null) return "secondary";
        switch (status) {
            case GENERATING: return "warning";
            case GENERATED: return "info";
            case VALIDATED: return "success";
            case REJECTED: return "danger";
            case OUTDATED: return "secondary";
            case GENERATION_FAILED: return "danger";
            default: return "secondary";
        }
    }
}
