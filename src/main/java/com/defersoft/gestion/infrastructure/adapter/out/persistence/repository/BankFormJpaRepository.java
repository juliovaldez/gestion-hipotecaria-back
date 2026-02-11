package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.BankFormEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para formatos bancarios
 */
@Repository
public interface BankFormJpaRepository extends JpaRepository<BankFormEntity, Long> {

    /**
     * Buscar formatos por cliente
     */
    List<BankFormEntity> findByClientIdAndDeletedAtIsNullOrderByGeneratedAtDesc(Long clientId);

    /**
     * Buscar formatos por cliente y banco
     */
    List<BankFormEntity> findByClientIdAndBankCodeAndDeletedAtIsNullOrderByGeneratedAtDesc(Long clientId, String bankCode);

    /**
     * Buscar formato por cliente y tipo de formato
     */
    Optional<BankFormEntity> findByClientIdAndFormTypeAndDeletedAtIsNull(Long clientId, String formType);

    /**
     * Buscar formatos por estado
     */
    List<BankFormEntity> findByFormStatusAndDeletedAtIsNull(String status);

    /**
     * Buscar formatos desactualizados
     */
    List<BankFormEntity> findByIsOutdatedTrueAndDeletedAtIsNull();

    /**
     * Buscar formatos por job de generación
     */
    Optional<BankFormEntity> findByGenerationJobId(String jobId);

    /**
     * Buscar formatos por cliente y tipo ordenados por versión
     */
    @Query("SELECT bf FROM BankFormEntity bf WHERE bf.clientId = :clientId AND bf.formType = :formType AND bf.deletedAt IS NULL ORDER BY bf.version DESC")
    List<BankFormEntity> findByClientIdAndFormTypeOrderByVersionDesc(@Param("clientId") Long clientId, @Param("formType") String formType);

    /**
     * Marcar formatos de un cliente como desactualizados
     */
    @Query("UPDATE BankFormEntity bf SET bf.isOutdated = true, bf.formStatus = 'OUTDATED', bf.updatedAt = CURRENT_TIMESTAMP WHERE bf.clientId = :clientId AND bf.deletedAt IS NULL AND bf.formStatus IN ('GENERATED', 'VALIDATED')")
    int markClientFormsAsOutdated(@Param("clientId") Long clientId);

    /**
     * Contar formatos por cliente
     */
    long countByClientIdAndDeletedAtIsNull(Long clientId);

    /**
     * Buscar formatos por cliente y estado
     */
    List<BankFormEntity> findByClientIdAndFormStatusAndDeletedAtIsNull(Long clientId, String status);
}
