package com.thuvien.backend.repository;

import com.thuvien.backend.entity.BanDoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BanDocRepository extends JpaRepository<BanDoc, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<BanDoc> findByCodeIgnoreCase(String code);
    List<BanDoc> findByHoTenContainingIgnoreCase(String hoTen);
    List<BanDoc> findByTrangThai(String trangThai);
}
