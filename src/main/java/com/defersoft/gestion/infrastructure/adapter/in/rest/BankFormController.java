package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.bankform.*;
import com.defersoft.gestion.application.service.BankFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para formatos bancarios
 */
@RestController
@RequestMapping("/api/v1/bank-forms")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Bank Forms", description = "Generación y gestión de formatos bancarios")
public class BankFormController {

    private final BankFormService bankFormService;

    @PostMapping("/generate")
    @Operation(summary = "Generar formatos bancarios", description = "Genera formatos bancarios para un cliente según el banco especificado")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<List<BankFormResponse>> generateBankForms(@Valid @RequestBody GenerateBankFormRequest request) {
        log.info("Generando formatos bancarios para cliente: {} - Banco: {}",
                request.getClientId(), request.getBankCode());
        List<BankFormResponse> response = bankFormService.generateBankForms(request);
        return ResponseEntity.accepted().body(response);
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Obtener formatos de un cliente", description = "Retorna todos los formatos bancarios generados para un cliente")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR', 'CLIENT')")
    public ResponseEntity<List<BankFormResponse>> getClientBankForms(@PathVariable Long clientId) {
        List<BankFormResponse> response = bankFormService.getClientBankForms(clientId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/client/{clientId}/bank/{bankCode}")
    @Operation(summary = "Obtener formatos por banco", description = "Retorna los formatos bancarios de un cliente filtrados por banco")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<List<BankFormResponse>> getClientBankFormsByBank(
            @PathVariable Long clientId,
            @PathVariable String bankCode) {
        List<BankFormResponse> response = bankFormService.getClientBankFormsByBank(clientId, bankCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{formId}")
    @Operation(summary = "Obtener formato por ID", description = "Retorna la información de un formato bancario específico")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR', 'CLIENT')")
    public ResponseEntity<BankFormResponse> getBankFormById(@PathVariable Long formId) {
        BankFormResponse response = bankFormService.getBankFormById(formId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    @Operation(summary = "Validar formato bancario", description = "Marca un formato como validado o rechazado")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<BankFormResponse> validateBankForm(
            @Valid @RequestBody ValidateBankFormRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        BankFormResponse response = bankFormService.validateBankForm(request, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/client/{clientId}/bank/{bankCode}/regenerate")
    @Operation(summary = "Regenerar formatos", description = "Regenera los formatos bancarios de un cliente para un banco específico")
    @PreAuthorize("hasAnyRole('BROKER', 'ADMINISTRATOR')")
    public ResponseEntity<List<BankFormResponse>> regenerateBankForms(
            @PathVariable Long clientId,
            @PathVariable String bankCode) {
        log.info("Regenerando formatos para cliente: {} - Banco: {}", clientId, bankCode);
        List<BankFormResponse> response = bankFormService.regenerateBankForms(clientId, bankCode);
        return ResponseEntity.accepted().body(response);
    }

    @DeleteMapping("/{formId}")
    @Operation(summary = "Eliminar formato bancario", description = "Elimina lógicamente un formato bancario")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Void> deleteBankForm(@PathVariable Long formId) {
        // TODO: Implementar soft delete
        return ResponseEntity.noContent().build();
    }
}
