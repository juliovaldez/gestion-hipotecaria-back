package com.defersoft.gestion.infrastructure.adapter.out.persistence.entity;

import com.defersoft.gestion.domain.model.BankForm;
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
 * Entidad JPA para formatos bancarios generados
 */
@Entity
@Table(name = "bank_forms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankFormEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_code", nullable = false)
    private BankForm.BankCode bankCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "form_type", nullable = false)
    private BankForm.FormType formType;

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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "field_mapping", columnDefinition = "JSONB")
    private Map<String, Object> fieldMapping;

    @Column(name = "completion_percentage")
    private Integer completionPercentage;

    @Column(name = "total_fields")
    private Integer totalFields;

    @Column(name = "filled_fields")
    private Integer filledFields;

    @Column(name = "missing_fields")
    private Integer missingFields;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "JSONB")
    private Map<String, Object> metadata;

    @Enumerated(EnumType.STRING)
    @Column(name = "form_status", nullable = false)
    private BankForm.FormStatus formStatus;

    @Column(name = "validated_by")
    private Long validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "validation_notes")
    private String validationNotes;

    @Column(name = "version")
    private Integer version = 1;

    @Column(name = "is_outdated")
    private Boolean isOutdated = false;

    @Column(name = "generation_job_id")
    private String generationJobId;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
