package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.user.CreateUserRequest;
import com.defersoft.gestion.application.dto.user.UserResponse;
import com.defersoft.gestion.domain.model.UserStatus;
import com.defersoft.gestion.domain.model.UserType;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserJpaRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserService userService;
    
    private CreateUserRequest createUserRequest;
    private UserEntity userEntity;
    
    @BeforeEach
    void setUp() {
        createUserRequest = new CreateUserRequest(
                "test@example.com",
                "password123",
                UserType.BROKER
        );
        
        userEntity = UserEntity.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash("$2a$12$hashedPassword")
                .userType(UserType.BROKER)
                .status(UserStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .build();
    }
    
    @Test
    void createUser_Success() {
        when(userRepository.existsByEmailAndDeletedAtIsNull(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$12$hashedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        UserResponse response = userService.createUser(createUserRequest);
        
        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals(UserType.BROKER, response.getUserType());
        assertEquals(UserStatus.PENDING_VERIFICATION, response.getStatus());
        
        verify(userRepository).save(any(UserEntity.class));
    }
    
    @Test
    void createUser_EmailAlreadyExists_ThrowsException() {
        when(userRepository.existsByEmailAndDeletedAtIsNull(anyString())).thenReturn(true);
        
        assertThrows(RuntimeException.class, () -> userService.createUser(createUserRequest));
        
        verify(userRepository, never()).save(any(UserEntity.class));
    }
    
    @Test
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        
        UserResponse response = userService.getUserById(1L);
        
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("test@example.com", response.getEmail());
    }
    
    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> userService.getUserById(1L));
    }
    
    @Test
    void deleteUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        
        userService.deleteUser(1L);
        
        verify(userRepository).save(argThat(user -> 
                user.getDeletedAt() != null && user.getStatus() == UserStatus.INACTIVE
        ));
    }
}
