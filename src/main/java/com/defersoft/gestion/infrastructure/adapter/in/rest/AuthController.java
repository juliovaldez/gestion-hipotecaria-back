package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.dto.auth.LoginRequest;
import com.defersoft.gestion.application.dto.auth.LoginResponse;
import com.defersoft.gestion.application.dto.auth.RefreshTokenRequest;
import com.defersoft.gestion.application.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para autenticación.
 * Endpoints públicos para login y refresh de tokens.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Login de usuario
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Refresh del access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh requested");
        LoginResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Logout (cliente debe eliminar tokens)
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        log.info("Logout requested");
        // En una implementación con Redis, aquí se invalidaría el token
        return ResponseEntity.ok().build();
    }
}
