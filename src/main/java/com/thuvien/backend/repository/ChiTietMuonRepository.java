package com.thuvien.backend.repository;

import com.thuvien.backend.entity.ChiTietMuon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChiTietMuonRepository extends JpaRepository<ChiTietMuon, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<ChiTietMuon> findByCodeIgnoreCase(String code);
    List<ChiTietMuon> findByPhieuMuon_Id(UUID phieuMuonId);
    void deleteByPhieuMuon_Id(UUID phieuMuonId);
    boolean existsByBanSaoSach_Id(UUID banSaoSachId);
    List<ChiTietMuon> findByTrangThaiTra(String trangThaiTra);
}
