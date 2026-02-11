package com.defersoft.gestion.domain.port;

import com.defersoft.gestion.domain.model.BankForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para formatos bancarios generados
 */
@Repository
public interface BankFormRepository extends JpaRepository<BankForm, Long> {

    /**
     * Buscar formatos por cliente
     */
    List<BankForm> findByClientIdAndDeletedAtIsNullOrderByGeneratedAtDesc(Long clientId);

    /**
     * Buscar formatos por cliente y banco
     */
    List<BankForm> findByClientIdAndBankCodeAndDeletedAtIsNullOrderByGeneratedAtDesc(Long clientId, BankForm.BankCode bankCode);

    /**
     * Buscar formato por cliente y tipo de formato
     */
    Optional<BankForm> findByClientIdAndFormTypeAndDeletedAtIsNull(Long clientId, BankForm.FormType formType);

    /**
     * Buscar formatos por estado
     */
    List<BankForm> findByFormStatusAndDeletedAtIsNull(BankForm.FormStatus status);

    /**
     * Buscar formatos desactualizados
     */
    List<BankForm> findByIsOutdatedTrueAndDeletedAtIsNull();

    /**
     * Buscar formatos por job de generación
     */
    Optional<BankForm> findByGenerationJobId(String jobId);

    /**
     * Buscar última versión de un formato
     */
    @Query("SELECT bf FROM BankForm bf WHERE bf.clientId = :clientId AND bf.formType = :formType AND bf.deletedAt IS NULL ORDER BY bf.version DESC")
    List<BankForm> findByClientIdAndFormTypeOrderByVersionDesc(@Param("clientId") Long clientId, @Param("formType") BankForm.FormType formType);

    /**
     * Marcar formatos de un cliente como desactualizados
     */
    @Query("UPDATE BankForm bf SET bf.isOutdated = true, bf.formStatus = 'OUTDATED', bf.updatedAt = CURRENT_TIMESTAMP WHERE bf.clientId = :clientId AND bf.deletedAt IS NULL AND bf.formStatus IN ('GENERATED', 'VALIDATED')")
    int markClientFormsAsOutdated(@Param("clientId") Long clientId);

    /**
     * Contar formatos por cliente
     */
    long countByClientIdAndDeletedAtIsNull(Long clientId);

    /**
     * Buscar formatos por cliente y estado
     */
    List<BankForm> findByClientIdAndFormStatusAndDeletedAtIsNull(Long clientId, BankForm.FormStatus status);
}
