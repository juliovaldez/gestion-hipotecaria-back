package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.auth.LoginRequest;
import com.defersoft.gestion.application.dto.auth.LoginResponse;
import com.defersoft.gestion.application.dto.auth.RefreshTokenRequest;
import com.defersoft.gestion.domain.model.User;
import com.defersoft.gestion.domain.model.UserStatus;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import com.defersoft.gestion.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticación.
 * Maneja el login, logout y refresh de tokens.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    
    /**
     * Autentica un usuario y genera tokens JWT
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // Buscar usuario por email
        UserEntity userEntity = userRepository.findByEmailAndDeletedAtIsNull(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        // Verificar si la cuenta está bloqueada
        if (userEntity.getLockedUntil() != null && 
            userEntity.getLockedUntil().isAfter(java.time.LocalDateTime.now())) {
            throw new RuntimeException("Account is locked. Try again later.");
        }
        
        // Verificar contraseña
        if (!passwordEncoder.matches(request.getPassword(), userEntity.getPasswordHash())) {
            // Incrementar intentos fallidos
            userEntity.setFailedLoginAttempts(
                (userEntity.getFailedLoginAttempts() == null ? 0 : userEntity.getFailedLoginAttempts()) + 1
            );
            
            // Bloquear después de 5 intentos
            if (userEntity.getFailedLoginAttempts() >= 5) {
                userEntity.setLockedUntil(java.time.LocalDateTime.now().plusMinutes(30));
            }
            
            userRepository.save(userEntity);
            throw new RuntimeException("Invalid credentials");
        }
        
        // Verificar estado del usuario
        if (!UserStatus.ACTIVE.equals(userEntity.getStatus())) {
            throw new RuntimeException("Account is not active");
        }
        
        // Reset intentos fallidos y actualizar último login
        userEntity.setFailedLoginAttempts(0);
        userEntity.setLockedUntil(null);
        userEntity.setLastLoginAt(java.time.LocalDateTime.now());
        userRepository.save(userEntity);
        
        // Generar tokens
        String accessToken = tokenProvider.generateAccessToken(
                userEntity.getId(),
                userEntity.getEmail(),
                userEntity.getUserType().name()
        );
        
        String refreshToken = tokenProvider.generateRefreshToken(userEntity.getId());
        
        log.info("User logged in successfully: {}", userEntity.getEmail());
        
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour
                .user(LoginResponse.UserInfo.builder()
                        .id(userEntity.getId())
                        .email(userEntity.getEmail())
                        .userType(userEntity.getUserType().name())
                        .status(userEntity.getStatus().name())
                        .build())
                .build();
    }
    
    /**
     * Refresca el access token usando un refresh token válido
     */
    @Transactional(readOnly = true)
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        // Validar refresh token
        if (!tokenProvider.validateToken(request.getRefreshToken())) {
            throw new RuntimeException("Invalid refresh token");
        }
        
        // Obtener usuario del token
        Long userId = tokenProvider.getUserIdFromToken(request.getRefreshToken());
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Verificar que el usuario siga activo
        if (!UserStatus.ACTIVE.equals(userEntity.getStatus()) || userEntity.getDeletedAt() != null) {
            throw new RuntimeException("User is not active");
        }
        
        // Generar nuevo access token
        String accessToken = tokenProvider.generateAccessToken(
                userEntity.getId(),
                userEntity.getEmail(),
                userEntity.getUserType().name()
        );
        
        log.info("Token refreshed for user: {}", userEntity.getEmail());
        
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(3600L)
                .user(LoginResponse.UserInfo.builder()
                        .id(userEntity.getId())
                        .email(userEntity.getEmail())
                        .userType(userEntity.getUserType().name())
                        .status(userEntity.getStatus().name())
                        .build())
                .build();
    }
}
