package com.thuvien.backend.repository;

import com.thuvien.backend.entity.PhieuMuon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PhieuMuonRepository extends JpaRepository<PhieuMuon, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<PhieuMuon> findByCodeIgnoreCase(String code);
    List<PhieuMuon> findByBanDoc_Id(UUID banDocId);
    List<PhieuMuon> findByTrangThai(String trangThai);
}
