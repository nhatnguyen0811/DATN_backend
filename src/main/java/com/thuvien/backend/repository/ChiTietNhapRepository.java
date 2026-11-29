package com.thuvien.backend.repository;

import com.thuvien.backend.entity.ChiTietNhap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChiTietNhapRepository extends JpaRepository<ChiTietNhap, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<ChiTietNhap> findByCodeIgnoreCase(String code);
    List<ChiTietNhap> findByPhieuNhap_Id(UUID phieuNhapId);
    void deleteByPhieuNhap_Id(UUID phieuNhapId);
}
