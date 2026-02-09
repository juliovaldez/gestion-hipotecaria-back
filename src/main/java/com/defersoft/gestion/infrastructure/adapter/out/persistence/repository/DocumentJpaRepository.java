package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.domain.model.DocumentStatus;
import com.defersoft.gestion.domain.model.DocumentType;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentJpaRepository extends JpaRepository<DocumentEntity, Long> {
    
    List<DocumentEntity> findAllByClientIdAndDeletedAtIsNull(Long clientId);
    
    List<DocumentEntity> findAllByClientIdAndStatusAndDeletedAtIsNull(Long clientId, DocumentStatus status);
    
    List<DocumentEntity> findAllByClientIdAndDocumentTypeAndDeletedAtIsNull(Long clientId, DocumentType documentType);
    
    long countByClientIdAndStatusAndDeletedAtIsNull(Long clientId, DocumentStatus status);
}
