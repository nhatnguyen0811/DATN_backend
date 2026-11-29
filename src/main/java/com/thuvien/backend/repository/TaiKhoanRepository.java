package com.thuvien.backend.repository;

import com.thuvien.backend.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<TaiKhoan> findByCodeIgnoreCase(String code);
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);
    boolean existsByTenDangNhap(String tenDangNhap);
    boolean existsByNhanVien_Id(UUID nhanVienId);
}
