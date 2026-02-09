package com.defersoft.gestion.infrastructure.adapter.out.persistence.repository;

import com.defersoft.gestion.domain.model.UserType;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
    
    Optional<UserEntity> findByEmailAndDeletedAtIsNull(String email);
    
    @Query("SELECT u FROM UserEntity u WHERE u.userType = :userType AND u.deletedAt IS NULL")
    List<UserEntity> findByUserType(UserType userType);
    
    boolean existsByEmailAndDeletedAtIsNull(String email);
}
