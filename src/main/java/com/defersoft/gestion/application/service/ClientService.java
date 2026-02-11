package com.defersoft.gestion.application.service;

import com.defersoft.gestion.application.dto.client.ClientRequest;
import com.defersoft.gestion.application.dto.client.ClientResponse;
import com.defersoft.gestion.application.dto.user.CreateUserRequest;
import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.domain.model.UserType;
import com.defersoft.gestion.shared.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.ClientEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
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
public class ClientService {
    
    private final ClientJpaRepository clientRepository;
    private final UserJpaRepository userRepository;
    private final UserService userService;
    
    @Transactional
    public ClientResponse createClient(String email, String password, Long brokerId, ClientRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos del cliente son requeridos");
        }
        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            throw new IllegalArgumentException("El nombre (firstName) es requerido");
        }
        if (request.getLastName() == null || request.getLastName().isBlank()) {
            throw new IllegalArgumentException("El apellido (lastName) es requerido");
        }
        if (request.getCurp() == null || request.getCurp().isBlank()) {
            throw new IllegalArgumentException("El CURP es requerido");
        }
        if (clientRepository.existsByCurpAndDeletedAtIsNull(request.getCurp())) {
            throw new RuntimeException("CURP already exists");
        }
        if (clientRepository.existsByRfcAndDeletedAtIsNull(request.getRfc())) {
            throw new RuntimeException("RFC already exists");
        }
        
        CreateUserRequest userRequest = new CreateUserRequest(email, password, UserType.CLIENT);
        var userResponse = userService.createUser(userRequest);
        
        ClientEntity client = ClientEntity.builder()
                .userId(userResponse.getId())
                .brokerId(brokerId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .secondLastName(request.getSecondLastName())
                .dateOfBirth(request.getDateOfBirth())
                .curp(request.getCurp())
                .rfc(request.getRfc())
                .phone(request.getPhone())
                .mobilePhone(request.getMobilePhone())
                .maritalStatus(request.getMaritalStatus())
                .currentAddress(request.getCurrentAddress())
                .currentCity(request.getCurrentCity())
                .currentState(request.getCurrentState())
                .currentPostalCode(request.getCurrentPostalCode())
                .yearsAtCurrentAddress(request.getYearsAtCurrentAddress())
                .employmentType(request.getEmploymentType())
                .employerName(request.getEmployerName())
                .jobTitle(request.getJobTitle())
                .yearsEmployed(request.getYearsEmployed())
                .monthlyIncome(request.getMonthlyIncome())
                .additionalIncome(request.getAdditionalIncome())
                .hasExistingMortgage(request.getHasExistingMortgage())
                .existingMortgageBalance(request.getExistingMortgageBalance())
                .hasCarLoan(request.getHasCarLoan())
                .carLoanBalance(request.getCarLoanBalance())
                .hasCreditCards(request.getHasCreditCards())
                .creditCardDebt(request.getCreditCardDebt())
                .otherDebts(request.getOtherDebts())
                .desiredPropertyValue(request.getDesiredPropertyValue())
                .desiredLoanAmount(request.getDesiredLoanAmount())
                .downPaymentAmount(request.getDownPaymentAmount())
                .desiredLoanTermYears(request.getDesiredLoanTermYears())
                .propertyType(request.getPropertyType())
                .propertyUse(request.getPropertyUse())
                .stage(ClientStage.FIRST_CALL)
                .notes(request.getNotes())
                .build();
        
        client = clientRepository.save(client);
        log.info("Client created: {}", client.getCurp());
        
        return mapToResponse(client, email);
    }
    
    @Transactional(readOnly = true)
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(client -> {
                    UserEntity user = userRepository.findById(client.getUserId()).orElse(null);
                    return mapToResponse(client, user != null ? user.getEmail() : null);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ClientResponse> getClientsByBroker(Long brokerId) {
        return clientRepository.findAllByBrokerIdAndDeletedAtIsNull(brokerId).stream()
                .map(client -> {
                    UserEntity user = userRepository.findById(client.getUserId()).orElse(null);
                    return mapToResponse(client, user != null ? user.getEmail() : null);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ClientResponse getClientById(Long id) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        
        if (client.getDeletedAt() != null) {
            throw new RuntimeException("Client not found");
        }
        
        UserEntity user = userRepository.findById(client.getUserId()).orElse(null);
        return mapToResponse(client, user != null ? user.getEmail() : null);
    }
    
    @Transactional
    public ClientResponse updateClient(Long id, ClientRequest request) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        
        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setSecondLastName(request.getSecondLastName());
        client.setDateOfBirth(request.getDateOfBirth());
        client.setPhone(request.getPhone());
        client.setMobilePhone(request.getMobilePhone());
        client.setMaritalStatus(request.getMaritalStatus());
        client.setCurrentAddress(request.getCurrentAddress());
        client.setCurrentCity(request.getCurrentCity());
        client.setCurrentState(request.getCurrentState());
        client.setCurrentPostalCode(request.getCurrentPostalCode());
        client.setYearsAtCurrentAddress(request.getYearsAtCurrentAddress());
        client.setEmploymentType(request.getEmploymentType());
        client.setEmployerName(request.getEmployerName());
        client.setJobTitle(request.getJobTitle());
        client.setYearsEmployed(request.getYearsEmployed());
        client.setMonthlyIncome(request.getMonthlyIncome());
        client.setAdditionalIncome(request.getAdditionalIncome());
        client.setHasExistingMortgage(request.getHasExistingMortgage());
        client.setExistingMortgageBalance(request.getExistingMortgageBalance());
        client.setHasCarLoan(request.getHasCarLoan());
        client.setCarLoanBalance(request.getCarLoanBalance());
        client.setHasCreditCards(request.getHasCreditCards());
        client.setCreditCardDebt(request.getCreditCardDebt());
        client.setOtherDebts(request.getOtherDebts());
        client.setDesiredPropertyValue(request.getDesiredPropertyValue());
        client.setDesiredLoanAmount(request.getDesiredLoanAmount());
        client.setDownPaymentAmount(request.getDownPaymentAmount());
        client.setDesiredLoanTermYears(request.getDesiredLoanTermYears());
        client.setPropertyType(request.getPropertyType());
        client.setPropertyUse(request.getPropertyUse());
        client.setNotes(request.getNotes());
        client.setStage(ClientStage.PROFILE_COMPLETE);
        
        client = clientRepository.save(client);
        log.info("Client updated: {}", client.getCurp());
        
        UserEntity user = userRepository.findById(client.getUserId()).orElse(null);
        return mapToResponse(client, user != null ? user.getEmail() : null);
    }
    
    private ClientResponse mapToResponse(ClientEntity entity, String email) {
        return ClientResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .brokerId(entity.getBrokerId())
                .email(email)
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .dateOfBirth(entity.getDateOfBirth())
                .curp(entity.getCurp())
                .rfc(entity.getRfc())
                .phone(entity.getPhone())
                .mobilePhone(entity.getMobilePhone())
                .maritalStatus(entity.getMaritalStatus())
                .currentAddress(entity.getCurrentAddress())
                .currentCity(entity.getCurrentCity())
                .currentState(entity.getCurrentState())
                .currentPostalCode(entity.getCurrentPostalCode())
                .employmentType(entity.getEmploymentType())
                .monthlyIncome(entity.getMonthlyIncome())
                .additionalIncome(entity.getAdditionalIncome())
                .desiredPropertyValue(entity.getDesiredPropertyValue())
                .desiredLoanAmount(entity.getDesiredLoanAmount())
                .stage(entity.getStage())
                .notes(entity.getNotes())
                .build();
    }

    @Transactional
    public void deleteClient(Long id) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        // Soft delete
        client.setDeletedAt(java.time.LocalDateTime.now());
        clientRepository.save(client);
        log.info("Client deleted: {}", client.getCurp());
    }

    @Transactional
    public ClientResponse updateClientStage(Long id, String stage) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        try {
            ClientStage newStage = ClientStage.valueOf(stage.toUpperCase());
            client.setStage(newStage);
            client.setStageUpdatedAt(java.time.LocalDateTime.now());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Etapa inválida: " + stage);
        }

        client = clientRepository.save(client);
        log.info("Client stage updated: {} -> {}", id, stage);

        UserEntity user = userRepository.findById(client.getUserId()).orElse(null);
        return mapToResponse(client, user != null ? user.getEmail() : null);
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> getClientsByStage(ClientStage stage) {
        return clientRepository.findAllByStageAndDeletedAtIsNull(stage).stream()
                .map(client -> {
                    UserEntity user = userRepository.findById(client.getUserId()).orElse(null);
                    return mapToResponse(client, user != null ? user.getEmail() : null);
                })
                .collect(Collectors.toList());
    }
}
