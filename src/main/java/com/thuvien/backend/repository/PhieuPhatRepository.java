package com.thuvien.backend.repository;

import com.thuvien.backend.entity.PhieuPhat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PhieuPhatRepository extends JpaRepository<PhieuPhat, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<PhieuPhat> findByCodeIgnoreCase(String code);
    List<PhieuPhat> findByTrangThai(String trangThai);
    List<PhieuPhat> findByChiTietMuon_Id(UUID chiTietMuonId);

    @Query("SELECT COALESCE(SUM(p.soTien), 0) FROM PhieuPhat p WHERE p.trangThai = 'Chưa thanh toán'")
    BigDecimal tongTienPhatChuaThanhToan();
}
