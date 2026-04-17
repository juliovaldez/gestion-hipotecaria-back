package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.bankform.*;
import com.defersoft.gestion.application.dto.client.ClientRequest;
import com.defersoft.gestion.application.dto.client.ClientResponse;
import com.defersoft.gestion.application.dto.client.CreateClientRequest;
import com.defersoft.gestion.application.dto.document.DocumentResponse;
import com.defersoft.gestion.application.service.BankFormService;
import com.defersoft.gestion.application.service.ClientService;
import com.defersoft.gestion.application.service.DocumentService;
import com.defersoft.gestion.application.service.PackageService;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.PackageEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
public class ClientController {
    
    private final ClientService clientService;
    private final BankFormService bankFormService;
    private final DocumentService documentService;
    private final PackageService packageService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }
    
    @GetMapping("/broker/{brokerId}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<List<ClientResponse>> getClientsByBroker(@PathVariable Long brokerId) {
        return ResponseEntity.ok(clientService.getClientsByBroker(brokerId));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<ClientResponse> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getClientById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody CreateClientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.createClient(
                        request.getEmail(),
                        request.getPassword(),
                        request.getBrokerId(),
                        request.getClientData()));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<ClientResponse> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }

    @GetMapping("/{id}/profile")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<ClientResponse> getClientProfile(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getClientById(id));
    }

    @PutMapping("/{id}/profile")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<ClientResponse> updateClientProfile(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }

    @PatchMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<ClientResponse> updateClientStage(
            @PathVariable Long id,
            @RequestBody UpdateStageRequest request) {
        return ResponseEntity.ok(clientService.updateClientStage(id, request.getStage()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Request para actualizar etapa del cliente
     */
    public static class UpdateStageRequest {
        private String stage;
        public String getStage() { return stage; }
        public void setStage(String stage) { this.stage = stage; }
    }

    @GetMapping("/{id}/documents")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<DocumentResponse>> getClientDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentsByClient(id));
    }

    @GetMapping("/{id}/bank-forms")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<BankFormResponse>> getClientBankForms(@PathVariable Long id) {
        List<BankFormResponse> forms = bankFormService.getClientBankForms(id);
        return ResponseEntity.ok(forms);
    }

    @GetMapping("/{id}/packages")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<PackageEntity>> getClientPackages(@PathVariable Long id) {
        return ResponseEntity.ok(packageService.getPackagesByClient(id));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<Object>> getClientHistory(@PathVariable Long id) {
        // El historial de cambios de etapa no está implementado aún en la BD.
        // Retorna lista vacía para que el frontend no falle.
        return ResponseEntity.ok(Collections.emptyList());
    }

    @PostMapping("/{id}/packages")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<BankFormResponse> createClientPackage(
            @PathVariable Long id,
            @RequestBody PackageOptionsRequest options) {
        // TODO: Implementar generación de paquete
        return ResponseEntity.accepted().build();
    }

    public static class PackageOptionsRequest {
        private String template;
        private Boolean includeExecutiveSummary;
        private String notes;
        public String getTemplate() { return template; }
        public void setTemplate(String template) { this.template = template; }
        public Boolean getIncludeExecutiveSummary() { return includeExecutiveSummary; }
        public void setIncludeExecutiveSummary(Boolean includeExecutiveSummary) { this.includeExecutiveSummary = includeExecutiveSummary; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}
