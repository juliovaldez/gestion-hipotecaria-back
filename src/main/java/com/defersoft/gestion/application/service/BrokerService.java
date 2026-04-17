package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.broker.BrokerRequest;
import com.defersoft.gestion.application.dto.broker.BrokerResponse;
import com.defersoft.gestion.application.dto.user.CreateUserRequest;
import com.defersoft.gestion.domain.model.UserType;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.BrokerEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.BrokerJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BrokerService {
    
    private final BrokerJpaRepository brokerRepository;
    private final UserJpaRepository userRepository;
    private final UserService userService;
    
    @Transactional
    public BrokerResponse createBroker(String email, String password, BrokerRequest request) {
        if (brokerRepository.existsByRfcAndDeletedAtIsNull(request.getRfc())) {
            throw new RuntimeException("RFC already exists");
        }
        
        CreateUserRequest userRequest = new CreateUserRequest(email, password, UserType.BROKER);
        var userResponse = userService.createUser(userRequest);
        
        BrokerEntity broker = BrokerEntity.builder()
                .userId(userResponse.getId())
                .rfc(request.getRfc())
                .phone(request.getPhone())
                .mobilePhone(request.getMobilePhone())
                .companyName(request.getCompanyName())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .licenseNumber(request.getLicenseNumber())
                .licenseExpiryDate(request.getLicenseExpiryDate())
                .commissionRate(request.getCommissionRate())
                .notes(request.getNotes())
                .build();
        
        broker = brokerRepository.save(broker);
        log.info("Broker created: {}", broker.getRfc());
        
        UserEntity user = userRepository.findById(broker.getUserId()).orElse(null);
        return mapToResponse(broker, user);
    }
    
    @Transactional(readOnly = true)
    public List<BrokerResponse> getAllBrokers() {
        return brokerRepository.findAllByDeletedAtIsNull().stream()
                .map(broker -> {
                    UserEntity user = userRepository.findById(broker.getUserId()).orElse(null);
                    return mapToResponse(broker, user);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BrokerResponse getBrokerByUserId(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        BrokerEntity broker = brokerRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RuntimeException("Broker profile not found for userId: " + userId));
        return mapToResponse(broker, user);
    }

    @Transactional(readOnly = true)
    public BrokerResponse getBrokerById(Long id) {
        BrokerEntity broker = brokerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Broker not found"));
        
        if (broker.getDeletedAt() != null) {
            throw new RuntimeException("Broker not found");
        }
        
        UserEntity user = userRepository.findById(broker.getUserId()).orElse(null);
        return mapToResponse(broker, user);
    }
    
    @Transactional
    public BrokerResponse updateBroker(Long id, BrokerRequest request) {
        BrokerEntity broker = brokerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Broker not found"));
        
        broker.setPhone(request.getPhone());
        broker.setMobilePhone(request.getMobilePhone());
        broker.setCompanyName(request.getCompanyName());
        broker.setAddress(request.getAddress());
        broker.setCity(request.getCity());
        broker.setState(request.getState());
        broker.setPostalCode(request.getPostalCode());
        broker.setLicenseNumber(request.getLicenseNumber());
        broker.setLicenseExpiryDate(request.getLicenseExpiryDate());
        broker.setCommissionRate(request.getCommissionRate());
        broker.setNotes(request.getNotes());
        
        broker = brokerRepository.save(broker);
        log.info("Broker updated: {}", broker.getRfc());
        
        UserEntity user = userRepository.findById(broker.getUserId()).orElse(null);
        return mapToResponse(broker, user);
    }
    
    @Transactional
    public void deleteBroker(Long id) {
        BrokerEntity broker = brokerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Broker not found"));
        
        broker.setDeletedAt(java.time.LocalDateTime.now());
        brokerRepository.save(broker);
        
        userService.deleteUser(broker.getUserId());
        log.info("Broker deleted: {}", broker.getRfc());
    }
    
    private BrokerResponse mapToResponse(BrokerEntity entity, UserEntity user) {
        return BrokerResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .email(user != null ? user.getEmail() : null)
                .rfc(entity.getRfc())
                .phone(entity.getPhone())
                .mobilePhone(entity.getMobilePhone())
                .companyName(entity.getCompanyName())
                .address(entity.getAddress())
                .city(entity.getCity())
                .state(entity.getState())
                .postalCode(entity.getPostalCode())
                .licenseNumber(entity.getLicenseNumber())
                .licenseExpiryDate(entity.getLicenseExpiryDate())
                .commissionRate(entity.getCommissionRate())
                .notes(entity.getNotes())
                .userStatus(user != null ? user.getStatus() : null)
                .build();
    }
}
