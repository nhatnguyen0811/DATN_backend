package com.thuvien.backend.repository;

import com.thuvien.backend.entity.NhaCungCap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<NhaCungCap> findByCodeIgnoreCase(String code);
    List<NhaCungCap> findByTenNccContainingIgnoreCase(String keyword);
}
