package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.user.CreateUserRequest;
import com.defersoft.gestion.application.dto.user.UserResponse;
import com.defersoft.gestion.domain.model.UserStatus;
import com.defersoft.gestion.domain.model.UserType;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmailAndDeletedAtIsNull(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        UserEntity user = UserEntity.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .userType(request.getUserType())
                .status(UserStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .build();
        
        user = userRepository.save(user);
        log.info("User created: {}", user.getEmail());
        
        return mapToResponse(user);
    }
    
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getDeletedAt() == null)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getDeletedAt() != null) {
            throw new RuntimeException("User not found");
        }
        
        return mapToResponse(user);
    }
    
    @Transactional
    public void deleteUser(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setDeletedAt(java.time.LocalDateTime.now());
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
        
        log.info("User deleted: {}", user.getEmail());
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, String status) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getDeletedAt() != null) {
            throw new RuntimeException("User not found");
        }

        UserStatus newStatus;
        try {
            newStatus = UserStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status + ". Valid values: ACTIVE, INACTIVE, PENDING_VERIFICATION, SUSPENDED");
        }

        user.setStatus(newStatus);
        if (newStatus == UserStatus.ACTIVE) {
            user.setEmailVerified(true);
        }
        userRepository.save(user);

        log.info("User {} status changed to {}", user.getEmail(), newStatus);
        return mapToResponse(user);
    }
    
    private UserResponse mapToResponse(UserEntity entity) {
        return UserResponse.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .userType(entity.getUserType())
                .status(entity.getStatus())
                .emailVerified(entity.getEmailVerified())
                .lastLoginAt(entity.getLastLoginAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
