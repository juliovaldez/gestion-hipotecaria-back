package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.bankform.*;
import com.defersoft.gestion.domain.model.BankForm;
import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.port.BankFormRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.ClientEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.storage.MinioStorageService;
import com.defersoft.gestion.shared.exception.BusinessException;
import com.defersoft.gestion.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de formatos bancarios
 * Genera formatos HSBC, Santander y Scotiabank
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BankFormService {

    private final BankFormRepository bankFormRepository;
    private final ClientJpaRepository clientJpaRepository;
    private final MinioStorageService storageService;

    @Value("${app.ai.service.url}")
    private String aiServiceUrl;

    /**
     * Generar formatos bancarios para un cliente
     */
    @Transactional
    public List<BankFormResponse> generateBankForms(GenerateBankFormRequest request) {
        BankForm.BankCode bankCode = BankForm.BankCode.valueOf(request.getBankCode().name());
        log.info("Generando formatos bancarios para cliente: {} - Banco: {}",
                request.getClientId(), bankCode);

        // Validar cliente
        ClientEntity client = clientJpaRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        // Validar que el cliente esté en etapa adecuada
        if (client.getStage() != ClientStage.PROFILE_COMPLETE &&
            client.getStage() != ClientStage.DOCUMENTATION_COMPLETE &&
            client.getStage() != ClientStage.DATA_EXTRACTED) {
            throw new BusinessException("El cliente debe completar el perfil y documentos antes de generar formatos");
        }

        List<BankForm> generatedForms = new ArrayList<>();

        // Determinar tipos de formato a generar
        List<BankForm.FormType> formTypes = determineFormTypes(bankCode, request.getFormTypes());

        for (BankForm.FormType formType : formTypes) {
            try {
                BankForm bankForm = generateSingleForm(client, bankCode, formType, request.getOptions());
                generatedForms.add(bankForm);
            } catch (Exception e) {
                log.error("Error generando formato {}: {}", formType, e.getMessage());
                // Crear registro de formato fallido
                BankForm failedForm = createFailedForm(client.getId(), bankCode, formType, e.getMessage());
                generatedForms.add(failedForm);
            }
        }

        return generatedForms.stream()
                .map(BankFormResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Generar un formato bancario individual
     */
    private BankForm generateSingleForm(ClientEntity client, BankForm.BankCode bankCode,
                                       BankForm.FormType formType, GenerateBankFormRequest.GenerationOptions options) {
        String jobId = UUID.randomUUID().toString();
        String fileName = generateFileName(client, bankCode, formType);

        BankForm form = BankForm.builder()
                .clientId(client.getId())
                .bankCode(bankCode)
                .formType(formType)
                .formName(getFormName(formType))
                .fileName(fileName)
                .formStatus(BankForm.FormStatus.GENERATING)
                .version(determineNextVersion(client.getId(), formType))
                .generationJobId(jobId)
                .metadata(createMetadata(client, options))
                .build();

        form = bankFormRepository.save(form);

        // TODO: Llamar al servicio Python IA para generar el formato
        // Por ahora, marcamos como completado con datos del perfil
        form = populateFormFromProfile(form, client);
        form.setGeneratedAt(LocalDateTime.now());

        return bankFormRepository.save(form);
    }

    /**
     * Llenar formato con datos del perfil del cliente
     */
    private BankForm populateFormFromProfile(BankForm form, ClientEntity client) {
        Map<String, Object> fieldMapping = new HashMap<>();

        // Datos personales
        fieldMapping.put("nombre_completo", Map.of(
                "value", client.getFirstName() + " " + client.getLastName() +
                        (client.getSecondLastName() != null ? " " + client.getSecondLastName() : ""),
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("rfc", Map.of(
                "value", client.getRfc(),
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("curp", Map.of(
                "value", client.getCurp(),
                "source", "PROFILE",
                "confidence", 1.0
        ));

        if (client.getDateOfBirth() != null) {
            fieldMapping.put("fecha_nacimiento", Map.of(
                    "value", client.getDateOfBirth().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    "source", "PROFILE",
                    "confidence", 1.0
            ));
        }

        // Datos de contacto
        fieldMapping.put("email", Map.of(
                "value", "", // Se obtiene de user
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("telefono", Map.of(
                "value", client.getPhone() != null ? client.getPhone() : client.getMobilePhone(),
                "source", "PROFILE",
                "confidence", 1.0
        ));

        // Dirección
        fieldMapping.put("direccion_completa", Map.of(
                "value", client.getCurrentAddress() != null ? client.getCurrentAddress() : "",
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("ciudad", Map.of(
                "value", client.getCurrentCity() != null ? client.getCurrentCity() : "",
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("estado", Map.of(
                "value", client.getCurrentState() != null ? client.getCurrentState() : "",
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("codigo_postal", Map.of(
                "value", client.getCurrentPostalCode() != null ? client.getCurrentPostalCode() : "",
                "source", "PROFILE",
                "confidence", 1.0
        ));

        // Datos laborales
        fieldMapping.put("empleador", Map.of(
                "value", client.getEmployerName() != null ? client.getEmployerName() : "",
                "source", "PROFILE",
                "confidence", 1.0
        ));

        fieldMapping.put("puesto", Map.of(
                "value", client.getJobTitle() != null ? client.getJobTitle() : "",
                "source", "PROFILE",
                "confidence", 1.0
        ));

        if (client.getMonthlyIncome() != null) {
            fieldMapping.put("ingreso_mensual", Map.of(
                    "value", client.getMonthlyIncome().toString(),
                    "source", "PROFILE",
                    "confidence", 1.0
            ));
        }

        // Datos del crédito
        if (client.getDesiredLoanAmount() != null) {
            fieldMapping.put("monto_credito", Map.of(
                    "value", client.getDesiredLoanAmount().toString(),
                    "source", "PROFILE",
                    "confidence", 1.0
            ));
        }

        if (client.getDownPaymentAmount() != null) {
            fieldMapping.put("enganche", Map.of(
                    "value", client.getDownPaymentAmount().toString(),
                    "source", "PROFILE",
                    "confidence", 1.0
            ));
        }

        if (client.getDesiredPropertyValue() != null) {
            fieldMapping.put("valor_inmueble", Map.of(
                    "value", client.getDesiredPropertyValue().toString(),
                    "source", "PROFILE",
                    "confidence", 1.0
            ));
        }

        form.setFieldMapping(fieldMapping);

        // Calcular estadísticas
        int totalFields = getTotalFieldsForForm(form.getFormType());
        int filledFields = fieldMapping.size();
        form.setTotalFields(totalFields);
        form.setFilledFields(filledFields);
        form.setMissingFields(totalFields - filledFields);
        form.calculateCompletion();

        // Actualizar estado
        if (form.getCompletionPercentage() >= 100) {
            form.setFormStatus(BankForm.FormStatus.GENERATED);
        } else if (form.getCompletionPercentage() >= 80) {
            form.setFormStatus(BankForm.FormStatus.GENERATED);
        } else {
            form.setFormStatus(BankForm.FormStatus.GENERATED);
        }

        return form;
    }

    /**
     * Crear formato fallido
     */
    private BankForm createFailedForm(Long clientId, BankForm.BankCode bankCode,
                                     BankForm.FormType formType, String errorMessage) {
        return BankForm.builder()
                .clientId(clientId)
                .bankCode(bankCode)
                .formType(formType)
                .formName(getFormName(formType))
                .formStatus(BankForm.FormStatus.GENERATION_FAILED)
                .totalFields(getTotalFieldsForForm(formType))
                .filledFields(0)
                .missingFields(getTotalFieldsForForm(formType))
                .completionPercentage(0)
                .metadata(Map.of("error", errorMessage))
                .build();
    }

    /**
     * Obtener formatos por cliente
     */
    public List<BankFormResponse> getClientBankForms(Long clientId) {
        List<BankForm> forms = bankFormRepository.findByClientIdAndDeletedAtIsNullOrderByGeneratedAtDesc(clientId);
        return forms.stream()
                .map(BankFormResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtener formatos por cliente y banco
     */
    public List<BankFormResponse> getClientBankFormsByBank(Long clientId, String bankCode) {
        BankForm.BankCode code = BankForm.BankCode.valueOf(bankCode.toUpperCase());
        List<BankForm> forms = bankFormRepository.findByClientIdAndBankCodeAndDeletedAtIsNullOrderByGeneratedAtDesc(clientId, code);
        return forms.stream()
                .map(BankFormResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtener formato por ID
     */
    public BankFormResponse getBankFormById(Long formId) {
        BankForm form = bankFormRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Formato bancario no encontrado"));
        return BankFormResponse.fromEntity(form);
    }

    /**
     * Validar formato bancario
     */
    @Transactional
    public BankFormResponse validateBankForm(ValidateBankFormRequest request, Long userId) {
        BankForm form = bankFormRepository.findById(request.getFormId())
                .orElseThrow(() -> new ResourceNotFoundException("Formato bancario no encontrado"));

        if (request.getApproved()) {
            form.validate(userId, request.getNotes());
        } else {
            // Rechazar formato
            form.setFormStatus(BankForm.FormStatus.REJECTED);
            form.setValidationNotes(request.getNotes());
        }

        form = bankFormRepository.save(form);
        return BankFormResponse.fromEntity(form);
    }

    /**
     * Regenerar formatos bancarios
     */
    @Transactional
    public List<BankFormResponse> regenerateBankForms(Long clientId, String bankCode) {
        log.info("Regenerando formatos para cliente: {} - Banco: {}", clientId, bankCode);

        // Marcar formatos existentes como desactualizados
        BankForm.BankCode code = BankForm.BankCode.valueOf(bankCode.toUpperCase());
        bankFormRepository.markClientFormsAsOutdated(clientId);

        // Generar nuevos formatos
        GenerateBankFormRequest request = GenerateBankFormRequest.builder()
                .clientId(clientId)
                .bankCode(GenerateBankFormRequest.BankCodeRequest.valueOf(bankCode))
                .regenerate(true)
                .build();

        return generateBankForms(request);
    }

    /**
     * Determinar tipos de formato a generar según el banco
     */
    private List<BankForm.FormType> determineFormTypes(BankForm.BankCode bankCode, List<GenerateBankFormRequest.FormTypeRequest> requestedTypes) {
        if (requestedTypes != null && !requestedTypes.isEmpty()) {
            return requestedTypes.stream()
                    .map(rt -> BankForm.FormType.valueOf(rt.name()))
                    .collect(Collectors.toList());
        }

        // Retornar todos los formatos del banco
        switch (bankCode) {
            case HSBC:
                return Arrays.asList(
                        BankForm.FormType.HSBC_CREDITO_HIPOTECARIO,
                        BankForm.FormType.HSBC_CARTA_SELECCION_PRODUCTOS,
                        BankForm.FormType.HSBC_DESCRIPCION_OCUPACION,
                        BankForm.FormType.HSBC_COTIZACION_IMSS,
                        BankForm.FormType.HSBC_VISOR_LABORAL
                );
            case SANTANDER:
                return Arrays.asList(
                        BankForm.FormType.SANTANDER_SOLICITUD_DIGITAL,
                        BankForm.FormType.SANTANDER_ANEXO_B,
                        BankForm.FormType.SANTANDER_CARTA_INGRESOS
                );
            case SCOTIABANK:
                return Arrays.asList(
                        BankForm.FormType.SCOTIABANK_SOLICITUD_PRINCIPAL,
                        BankForm.FormType.SCOTIABANK_ANEXO_B
                );
            default:
                return Collections.emptyList();
        }
    }

    /**
     * Obtener nombre del formato
     */
    private String getFormName(BankForm.FormType formType) {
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
                return formType.name();
        }
    }

    /**
     * Generar nombre de archivo
     */
    private String generateFileName(ClientEntity client, BankForm.BankCode bankCode, BankForm.FormType formType) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String bankName = bankCode.name().toLowerCase();
        String formName = formType.name().toLowerCase().replace("_", "-");
        String clientName = (client.getFirstName() + "_" + client.getLastName()).toLowerCase().replace(" ", "_");

        return String.format("formato_%s_%s_%s_%s.pdf", bankName, formName, clientName, timestamp);
    }

    /**
     * Determinar siguiente versión de formato
     */
    private int determineNextVersion(Long clientId, BankForm.FormType formType) {
        List<BankForm> existingForms = bankFormRepository.findByClientIdAndFormTypeOrderByVersionDesc(clientId, formType);
        return existingForms.isEmpty() ? 1 : existingForms.get(0).getVersion() + 1;
    }

    /**
     * Obtener total de campos por tipo de formato
     */
    private int getTotalFieldsForForm(BankForm.FormType formType) {
        switch (formType) {
            case HSBC_CREDITO_HIPOTECARIO:
                return 319;
            case HSBC_CARTA_SELECCION_PRODUCTOS:
                return 68;
            case HSBC_DESCRIPCION_OCUPACION:
            case HSBC_COTIZACION_IMSS:
                return 6;
            case HSBC_VISOR_LABORAL:
                return 7;
            case SANTANDER_SOLICITUD_DIGITAL:
                return 351;
            case SANTANDER_ANEXO_B:
                return 10;
            case SANTANDER_CARTA_INGRESOS:
                return 15;
            case SCOTIABANK_SOLICITUD_PRINCIPAL:
                return 402;
            case SCOTIABANK_ANEXO_B:
                return 6;
            default:
                return 100;
        }
    }

    /**
     * Crear metadata para el formato
     */
    private Map<String, Object> createMetadata(ClientEntity client, GenerateBankFormRequest.GenerationOptions options) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("client_name", client.getFirstName() + " " + client.getLastName());
        metadata.put("client_id", client.getId());
        metadata.put("generation_timestamp", LocalDateTime.now().toString());

        if (options != null) {
            metadata.put("validate_completeness", options.getValidateCompleteness());
            metadata.put("mapping_level", options.getMappingLevel());
            metadata.put("include_executive_summary", options.getIncludeExecutiveSummary());
            if (options.getNotes() != null) {
                metadata.put("notes", options.getNotes());
            }
        }

        return metadata;
    }

    /**
     * Marcar formatos de un cliente como desactualizados
     * Se llama cuando cambia el perfil o documentos del cliente
     */
    @Transactional
    public void markClientFormsAsOutdated(Long clientId) {
        int updated = bankFormRepository.markClientFormsAsOutdated(clientId);
        log.info("Marcados {} formatos como desactualizados para cliente: {}", updated, clientId);
    }
}
