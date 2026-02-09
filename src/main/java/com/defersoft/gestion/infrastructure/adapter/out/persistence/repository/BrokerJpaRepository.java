package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.BrokerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrokerJpaRepository extends JpaRepository<BrokerEntity, Long> {
    
    Optional<BrokerEntity> findByUserIdAndDeletedAtIsNull(Long userId);
    
    Optional<BrokerEntity> findByRfcAndDeletedAtIsNull(String rfc);
    
    List<BrokerEntity> findAllByDeletedAtIsNull();
    
    boolean existsByRfcAndDeletedAtIsNull(String rfc);
}
