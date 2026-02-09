package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.domain.model.PackageStatus;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.PackageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PackageJpaRepository extends JpaRepository<PackageEntity, Long> {
    
    List<PackageEntity> findAllByClientIdAndDeletedAtIsNull(Long clientId);
    
    List<PackageEntity> findAllByStatusAndDeletedAtIsNull(PackageStatus status);
}
