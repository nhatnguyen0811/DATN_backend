package com.thuvien.backend.repository;

import com.thuvien.backend.entity.NhaXuatBan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NhaXuatBanRepository extends JpaRepository<NhaXuatBan, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<NhaXuatBan> findByCodeIgnoreCase(String code);
    List<NhaXuatBan> findByTenNxbContainingIgnoreCase(String keyword);
}
