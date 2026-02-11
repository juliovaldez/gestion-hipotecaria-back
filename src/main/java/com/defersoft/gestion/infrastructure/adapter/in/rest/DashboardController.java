package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para estadísticas de dashboards
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Estadísticas para dashboards")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "Estadísticas generales", description = "Obtiene métricas generales del sistema")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<DashboardService.DashboardStatsResponse> getGeneralStats() {
        return ResponseEntity.ok(dashboardService.getGeneralStats());
    }

    @GetMapping("/broker/{brokerId}")
    @Operation(summary = "Estadísticas de broker", description = "Obtiene métricas específicas de un broker")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<DashboardService.BrokerDashboardStats> getBrokerStats(@PathVariable Long brokerId) {
        return ResponseEntity.ok(dashboardService.getBrokerStats(brokerId));
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Estadísticas de cliente", description = "Obtiene métricas específicas de un cliente")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<DashboardService.ClientDashboardStats> getClientStats(@PathVariable Long clientId) {
        return ResponseEntity.ok(dashboardService.getClientStats(clientId));
    }

    @GetMapping("/brokers/performance")
    @Operation(summary = "Rendimiento de brokers", description = "Obtiene comparativa de rendimiento entre brokers")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<List<DashboardService.BrokerPerformance>> getBrokersPerformance() {
        return ResponseEntity.ok(dashboardService.getBrokersPerformance());
    }
}
