package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.broker.BrokerRequest;
import com.defersoft.gestion.application.dto.broker.BrokerResponse;
import com.defersoft.gestion.application.service.BrokerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/brokers")
@RequiredArgsConstructor
public class BrokerController {
    
    private final BrokerService brokerService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<List<BrokerResponse>> getAllBrokers() {
        return ResponseEntity.ok(brokerService.getAllBrokers());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('BROKER')")
    public ResponseEntity<BrokerResponse> getMyBrokerProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(brokerService.getBrokerByUserId(userId));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<BrokerResponse> getBrokerById(@PathVariable Long id) {
        return ResponseEntity.ok(brokerService.getBrokerById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<BrokerResponse> createBroker(
            @Valid @RequestBody Map<String, Object> request) {
        String email = (String) request.get("email");
        String password = (String) request.get("password");
        BrokerRequest brokerRequest = new BrokerRequest();
        brokerRequest.setRfc((String) request.get("rfc"));
        brokerRequest.setPhone((String) request.get("phone"));
        brokerRequest.setMobilePhone((String) request.get("mobilePhone"));
        brokerRequest.setCompanyName((String) request.get("companyName"));
        brokerRequest.setAddress((String) request.get("address"));
        brokerRequest.setCity((String) request.get("city"));
        brokerRequest.setState((String) request.get("state"));
        brokerRequest.setPostalCode((String) request.get("postalCode"));
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(brokerService.createBroker(email, password, brokerRequest));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<BrokerResponse> updateBroker(
            @PathVariable Long id,
            @Valid @RequestBody BrokerRequest request) {
        return ResponseEntity.ok(brokerService.updateBroker(id, request));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Void> deleteBroker(@PathVariable Long id) {
        brokerService.deleteBroker(id);
        return ResponseEntity.noContent().build();
    }
}
