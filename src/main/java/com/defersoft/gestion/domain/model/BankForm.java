package com.defersoft.gestion.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato bancario generado para un cliente
 * Contiene metadatos del llenado de formatos bancarios
 */
@Entity
@Table(name = "bank_forms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankForm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_code", nullable = false)
    private BankCode bankCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "form_type", nullable = false)
    private FormType formType;

    @Column(name = "form_name", nullable = false)
    private String formName;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_url")
    private String fileUrl;

    @Column(name = "file_size")
    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "mime_type")
    private MimeType mimeType;

    /**
     * Mapeo de campos del formato
     * { "fieldName": {"value": "...", "source": "PROFILE|DOCUMENT|DEFAULT", "confidence": 1.0 } }
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "field_mapping", columnDefinition = "JSONB")
    private Map<String, Object> fieldMapping;

    /**
     * Porcentaje de completitud del formato (0-100)
     */
    @Column(name = "completion_percentage")
    private Integer completionPercentage;

    /**
     * Número total de campos del formato
     */
    @Column(name = "total_fields")
    private Integer totalFields;

    /**
     * Número de campos llenados exitosamente
     */
    @Column(name = "filled_fields")
    private Integer filledFields;

    /**
     * Número de campos no llenados por falta de información
     */
    @Column(name = "missing_fields")
    private Integer missingFields;

    /**
     * Metadatos adicionales del formato
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "JSONB")
    private Map<String, Object> metadata;

    @Enumerated(EnumType.STRING)
    @Column(name = "form_status", nullable = false)
    private FormStatus formStatus;

    /**
     * Usuario que validó el formato
     */
    @Column(name = "validated_by")
    private Long validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    /**
     * Comentarios sobre la validación
     */
    @Column(name = "validation_notes")
    private String validationNotes;

    /**
     * Versión del formato (para regeneraciones)
     */
    @Column(name = "version")
    private Integer version = 1;

    /**
     * Indica si el formato está desactualizado por cambios en datos
     */
    @Column(name = "is_outdated")
    private Boolean isOutdated = false;

    /**
     * ID del job de generación
     */
    @Column(name = "generation_job_id")
    private String generationJobId;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Códigos de bancos soportados en MVP Fase 1
     */
    public enum BankCode {
        HSBC,
        SANTANDER,
        SCOTIABANK,
        // Fase 2 (v1.1)
        BANORTE,
        BANAMEX,
        BANREGIO
    }

    /**
     * Tipos de formato bancario
     */
    public enum FormType {
        // HSBC
        HSBC_CREDITO_HIPOTECARIO,
        HSBC_CARTA_SELECCION_PRODUCTOS,
        HSBC_DESCRIPCION_OCUPACION,
        HSBC_COTIZACION_IMSS,
        HSBC_VISOR_LABORAL,

        // Santander
        SANTANDER_SOLICITUD_DIGITAL,
        SANTANDER_ANEXO_B,
        SANTANDER_CARTA_INGRESOS,

        // Scotiabank
        SCOTIABANK_SOLICITUD_PRINCIPAL,
        SCOTIABANK_ANEXO_B,

        // Genéricos
        GENERIC_APPLICATION
    }

    /**
     * Tipos MIME soportados
     */
    public enum MimeType {
        APPLICATION_PDF,
        APPLICATION_VND_MS_EXCEL,
        APPLICATION_VND_OPENXMLFORMATS_OFFICEDOCUMENT_SPREADSHEETML_SHEET,
        APPLICATION_MSWORD,
        APPLICATION_VND_OPENXMLFORMATS_OFFICEDOCUMENT_WORDPROCESSINGML_DOCUMENT
    }

    /**
     * Estados del formato bancario
     */
    public enum FormStatus {
        GENERATING,
        GENERATED,
        VALIDATED,
        REJECTED,
        OUTDATED,
        GENERATION_FAILED
    }

    /**
     * Marcar el formato como desactualizado
     * Se llama cuando cambia el perfil o documentos del cliente
     */
    public void markAsOutdated() {
        this.isOutdated = true;
        this.formStatus = FormStatus.OUTDATED;
    }

    /**
     * Validar el formato
     */
    public void validate(Long userId, String notes) {
        this.formStatus = FormStatus.VALIDATED;
        this.validatedBy = userId;
        this.validatedAt = LocalDateTime.now();
        this.validationNotes = notes;
    }

    /**
     * Calcular porcentaje de completitud
     */
    public void calculateCompletion() {
        if (totalFields == null || totalFields == 0) {
            this.completionPercentage = 0;
        } else {
            this.completionPercentage = (filledFields * 100) / totalFields;
        }
    }
}
