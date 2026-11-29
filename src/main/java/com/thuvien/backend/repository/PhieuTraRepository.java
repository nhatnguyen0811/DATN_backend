package com.thuvien.backend.repository;

import com.thuvien.backend.entity.PhieuTra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PhieuTraRepository extends JpaRepository<PhieuTra, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<PhieuTra> findByCodeIgnoreCase(String code);
    List<PhieuTra> findByPhieuMuon_Id(UUID phieuMuonId);
}
