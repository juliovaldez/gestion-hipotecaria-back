package com.defersoft.gestion.application.service;

import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.model.DocumentStatus;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.BrokerEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.ClientEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.DocumentEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.BrokerJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.DocumentJpaRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de estadísticas para dashboards
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final ClientJpaRepository clientRepository;
    private final DocumentJpaRepository documentRepository;
    private final BrokerJpaRepository brokerRepository;

    /**
     * Obtener estadísticas generales para dashboard de administrador
     */
    public DashboardStatsResponse getGeneralStats() {
        // Total clientes
        long totalClients = clientRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null)
                .count();

        // Total brokers
        long totalBrokers = brokerRepository.findAll().stream()
                .filter(b -> b.getDeletedAt() == null)
                .count();

        // Total documentos
        long totalDocuments = documentRepository.findAll().stream()
                .filter(d -> d.getDeletedAt() == null)
                .count();

        // Aplicaciones en proceso
        long applicationsInProgress = clientRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null &&
                        c.getStage() != ClientStage.APPROVED &&
                        c.getStage() != ClientStage.REJECTED)
                .count();

        // Documentos pendientes
        long pendingDocuments = documentRepository.findAll().stream()
                .filter(d -> d.getDeletedAt() == null &&
                        d.getStatus() == DocumentStatus.PENDING)
                .count();

        // Tasa de aprobación del mes
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0);
        long approvedThisMonth = clientRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null &&
                        c.getStage() == ClientStage.APPROVED &&
                        c.getStageUpdatedAt() != null &&
                        c.getStageUpdatedAt().isAfter(startOfMonth))
                .count();
        long totalThisMonth = clientRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null &&
                        c.getStage() == ClientStage.APPROVED &&
                        c.getStageUpdatedAt() != null &&
                        c.getStageUpdatedAt().isAfter(startOfMonth))
                .count();

        double approvalRate = totalThisMonth > 0 ? (approvedThisMonth * 100.0 / totalThisMonth) : 0.0;

        return DashboardStatsResponse.builder()
                .totalClients(totalClients)
                .totalBrokers(totalBrokers)
                .totalDocuments(totalDocuments)
                .applicationsInProgress(applicationsInProgress)
                .pendingDocuments(pendingDocuments)
                .approvalRateThisMonth(approvalRate)
                .build();
    }

    /**
     * Obtener estadísticas para dashboard de broker
     */
    public BrokerDashboardStats getBrokerStats(Long brokerId) {
        List<ClientEntity> clients = clientRepository.findAllByBrokerIdAndDeletedAtIsNull(brokerId);

        // Conteos por etapa
        Map<String, Long> stageDistribution = clients.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getStage().name(),
                        Collectors.counting()
                ));

        // Documentos pendientes de revisión
        List<Long> clientIds = clients.stream().map(ClientEntity::getId).collect(Collectors.toList());
        long pendingDocuments = clientIds.isEmpty() ? 0 :
                documentRepository.findAllByClientIdAndStatusAndDeletedAtIsNull(
                        clientIds.get(0), DocumentStatus.PENDING).stream()
                        .filter(d -> clientIds.contains(d.getClientId()))
                        .count();

        // Acciones recientes (cambios de etapa en última semana)
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        long recentActivity = clients.stream()
                .filter(c -> c.getStageUpdatedAt() != null &&
                        c.getStageUpdatedAt().isAfter(oneWeekAgo))
                .count();

        // Clientes con documentación completa
        long docsComplete = clients.stream()
                .filter(c -> c.getStage() == ClientStage.DOCUMENTATION_COMPLETE)
                .count();

        return BrokerDashboardStats.builder()
                .totalClients((long) clients.size())
                .byStage(stageDistribution)
                .pendingDocuments(pendingDocuments)
                .recentActivity(recentActivity)
                .documentationComplete(docsComplete)
                .build();
    }

    /**
     * Obtener estadísticas para dashboard de cliente
     */
    public ClientDashboardStats getClientStats(Long clientId) {
        ClientEntity client = clientRepository.findById(clientId)
                .orElse(null);

        if (client == null || client.getDeletedAt() != null) {
            throw new RuntimeException("Cliente no encontrado");
        }

        // Calcular progreso de perfil
        int profileProgress = calculateProfileProgress(client);

        // Documentos por estado
        Map<String, Long> documentStatus = new HashMap<>();
        List<DocumentEntity> documents = documentRepository.findAllByClientIdAndDeletedAtIsNull(clientId);
        documentStatus.put("total", (long) documents.size());
        documentStatus.put("approved", documents.stream().filter(d -> d.getStatus() == DocumentStatus.APPROVED).count());
        documentStatus.put("pending", documents.stream().filter(d -> d.getStatus() == DocumentStatus.PENDING).count());
        documentStatus.put("rejected", documents.stream().filter(d -> d.getStatus() == DocumentStatus.REJECTED).count());

        // Próximos pasos según etapa
        List<String> nextSteps = getNextStepsForStage(client.getStage());

        // Información del crédito
        CreditInfo creditInfo = CreditInfo.builder()
                .desiredLoanAmount(client.getDesiredLoanAmount())
                .desiredPropertyValue(client.getDesiredPropertyValue())
                .downPaymentAmount(client.getDownPaymentAmount())
                .desiredLoanTermYears(client.getDesiredLoanTermYears())
                .monthlyIncome(client.getMonthlyIncome())
                .build();

        return ClientDashboardStats.builder()
                .clientId(client.getId())
                .currentStage(client.getStage().name())
                .profileProgress(profileProgress)
                .documentStatus(documentStatus)
                .nextSteps(nextSteps)
                .creditInfo(creditInfo)
                .build();
    }

    /**
     * Obtener rendimiento de brokers
     */
    public List<BrokerPerformance> getBrokersPerformance() {
        List<BrokerEntity> brokers = brokerRepository.findAll().stream()
                .filter(b -> b.getDeletedAt() == null)
                .collect(Collectors.toList());

        return brokers.stream()
                .map(broker -> {
                    List<ClientEntity> brokerClients = clientRepository
                            .findAllByBrokerIdAndDeletedAtIsNull(broker.getId());

                    long totalClients = brokerClients.size();
                    long approvedThisMonth = brokerClients.stream()
                            .filter(c -> c.getStage() == ClientStage.APPROVED &&
                                    c.getStageUpdatedAt() != null &&
                                    c.getStageUpdatedAt().isAfter(LocalDateTime.now().withDayOfMonth(1)))
                            .count();
                    long docsComplete = brokerClients.stream()
                            .filter(c -> c.getStage() == ClientStage.DOCUMENTATION_COMPLETE ||
                                    c.getStage().ordinal() >= ClientStage.DOCUMENTATION_COMPLETE.ordinal())
                            .count();

                    return BrokerPerformance.builder()
                            .brokerId(broker.getId())
                            .brokerName(broker.getCompanyName() != null ? broker.getCompanyName() : "Broker " + broker.getId())
                            .totalClients(totalClients)
                            .approvalsThisMonth(approvedThisMonth)
                            .documentationComplete(docsComplete)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getTotalClients(), a.getTotalClients()))
                .collect(Collectors.toList());
    }

    /**
     * Calcular progreso del perfil (0-100)
     */
    private int calculateProfileProgress(ClientEntity client) {
        int fields = 0;
        int completed = 0;

        // Campos obligatorios (30 puntos)
        if (client.getFirstName() != null) completed++;
        if (client.getLastName() != null) completed++;
        if (client.getDateOfBirth() != null) completed++;
        if (client.getCurp() != null) completed++;
        if (client.getRfc() != null) completed++;
        if (client.getPhone() != null) completed++;
        if (client.getCurrentAddress() != null) completed++;
        if (client.getCurrentCity() != null) completed++;
        if (client.getCurrentState() != null) completed++;
        if (client.getCurrentPostalCode() != null) completed++;
        if (client.getMaritalStatus() != null) completed++;
        fields = 15;

        // Datos laborales (5 puntos)
        if (client.getEmploymentType() != null) completed++;
        if (client.getMonthlyIncome() != null) completed++;
        fields += 2;

        // Datos del crédito (4 puntos)
        if (client.getDesiredLoanAmount() != null) completed++;
        if (client.getDesiredPropertyValue() != null) completed++;
        if (client.getDownPaymentAmount() != null) completed++;
        fields += 3;

        return (completed * 100) / fields;
    }

    /**
     * Obtener próximos pasos según etapa actual
     */
    private List<String> getNextStepsForStage(ClientStage stage) {
        List<String> steps = new ArrayList<>();

        switch (stage) {
            case FIRST_CALL:
                steps.add("Completar perfil de cliente");
                steps.add("Cargar documentos iniciales");
                break;
            case PROFILE_COMPLETE:
                steps.add("Cargar documentación requerida");
                steps.add("Esperar validación de documentos");
                break;
            case DOCUMENTATION_LOADING:
                steps.add("Completar carga de documentos");
                steps.add("Todos los documentos son obligatorios");
                break;
            case DOCUMENTATION_COMPLETE:
                steps.add("Esperar extracción de datos");
                steps.add("Revisar datos extraídos");
                break;
            case DATA_EXTRACTED:
                steps.add("Validar datos extraídos");
                steps.add("Generar formatos bancarios");
                break;
            case BANK_SELECTION:
                steps.add("Seleccionar banco objetivo");
                steps.add("Generar formatos bancarios");
                break;
            case FILLING_BANK_FORMS:
                steps.add("Esperar generación de formatos");
                steps.add("Validar formatos generados");
                break;
            case FORMS_GENERATED:
                steps.add("Validar formatos bancarios");
                steps.add("Generar paquete de documentación");
                break;
            case PACKAGE_READY:
                steps.add("Descargar paquete de documentación");
                steps.add("Presentar a institución bancaria");
                break;
            default:
                steps.add("Contactar al broker");
                break;
        }

        return steps;
    }

    /**
     * Response de estadísticas generales
     */
    @Data
    @lombok.Builder
    public static class DashboardStatsResponse {
        private Long totalClients;
        private Long totalBrokers;
        private Long totalDocuments;
        private Long applicationsInProgress;
        private Long pendingDocuments;
        private Double approvalRateThisMonth;
    }

    /**
     * Response de estadísticas de broker
     */
    @Data
    @lombok.Builder
    public static class BrokerDashboardStats {
        private Long totalClients;
        private Map<String, Long> byStage;
        private Long pendingDocuments;
        private Long recentActivity;
        private Long documentationComplete;
    }

    /**
     * Response de estadísticas de cliente
     */
    @Data
    @lombok.Builder
    public static class ClientDashboardStats {
        private Long clientId;
        private String currentStage;
        private Integer profileProgress;
        private Map<String, Long> documentStatus;
        private List<String> nextSteps;
        private CreditInfo creditInfo;
    }

    /**
     * Información del crédito
     */
    @Data
    @lombok.Builder
    public static class CreditInfo {
        private BigDecimal desiredLoanAmount;
        private BigDecimal desiredPropertyValue;
        private BigDecimal downPaymentAmount;
        private Integer desiredLoanTermYears;
        private BigDecimal monthlyIncome;
    }

    /**
     * Performance de broker
     */
    @Data
    @lombok.Builder
    public static class BrokerPerformance {
        private Long brokerId;
        private String brokerName;
        private Long totalClients;
        private Long approvalsThisMonth;
        private Long documentationComplete;
    }
}
