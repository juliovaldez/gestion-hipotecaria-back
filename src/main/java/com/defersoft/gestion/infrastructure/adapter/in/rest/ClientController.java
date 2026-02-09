package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.client.ClientRequest;
import com.defersoft.gestion.application.dto.client.ClientResponse;
import com.defersoft.gestion.application.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
public class ClientController {
    
    private final ClientService clientService;
    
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
    public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody Map<String, Object> request) {
        String email = (String) request.get("email");
        String password = (String) request.get("password");
        Long brokerId = ((Number) request.get("brokerId")).longValue();
        
        ClientRequest clientRequest = new ClientRequest();
        // Map fields from request
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.createClient(email, password, brokerId, clientRequest));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<ClientResponse> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }
}
