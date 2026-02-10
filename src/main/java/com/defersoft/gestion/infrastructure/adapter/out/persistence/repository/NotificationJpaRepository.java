package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, Long> {
    
    List<NotificationEntity> findAllByUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long userId);
    
    long countByUserIdAndIsReadFalseAndDeletedAtIsNull(Long userId);
}
