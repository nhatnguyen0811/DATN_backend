package com.thuvien.backend.repository;

import com.thuvien.backend.entity.KeSach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface KeSachRepository extends JpaRepository<KeSach, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<KeSach> findByCodeIgnoreCase(String code);
    boolean existsByTenKeIgnoreCase(String tenKe);
    Optional<KeSach> findByTenKeIgnoreCase(String tenKe);
}

