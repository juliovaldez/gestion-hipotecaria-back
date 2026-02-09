package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.domain.model.ClientStage;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientJpaRepository extends JpaRepository<ClientEntity, Long> {
    
    Optional<ClientEntity> findByUserIdAndDeletedAtIsNull(Long userId);
    
    List<ClientEntity> findAllByBrokerIdAndDeletedAtIsNull(Long brokerId);
    
    List<ClientEntity> findAllByStageAndDeletedAtIsNull(ClientStage stage);
    
    @Query("SELECT c FROM ClientEntity c WHERE c.brokerId = :brokerId AND c.stage = :stage AND c.deletedAt IS NULL")
    List<ClientEntity> findByBrokerIdAndStage(Long brokerId, ClientStage stage);
    
    boolean existsByCurpAndDeletedAtIsNull(String curp);
    
    boolean existsByRfcAndDeletedAtIsNull(String rfc);
}
