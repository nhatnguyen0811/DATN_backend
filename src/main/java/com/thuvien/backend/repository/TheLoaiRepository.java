package com.thuvien.backend.repository;

import com.thuvien.backend.entity.TheLoai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TheLoaiRepository extends JpaRepository<TheLoai, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<TheLoai> findByCodeIgnoreCase(String code);
    boolean existsByTenTheLoaiIgnoreCase(String tenTheLoai);
}
