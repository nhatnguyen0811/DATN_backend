package com.thuvien.backend.repository;

import com.thuvien.backend.entity.NhanVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<NhanVien> findByCodeIgnoreCase(String code);
    List<NhanVien> findByHoTenContainingIgnoreCase(String hoTen);
}
