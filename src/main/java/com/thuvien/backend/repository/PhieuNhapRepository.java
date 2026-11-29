package com.thuvien.backend.repository;

import com.thuvien.backend.entity.PhieuNhap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PhieuNhapRepository extends JpaRepository<PhieuNhap, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<PhieuNhap> findByCodeIgnoreCase(String code);
    List<PhieuNhap> findByNhaCungCap_Id(UUID nhaCungCapId);
}
