package com.thuvien.backend.repository;

import com.thuvien.backend.entity.BanSaoSach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BanSaoSachRepository extends JpaRepository<BanSaoSach, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<BanSaoSach> findByCodeIgnoreCase(String code);
    Optional<BanSaoSach> findByMaVach(String maVach);
    boolean existsByMaVach(String maVach);
    List<BanSaoSach> findBySach_Id(UUID sachId);
    List<BanSaoSach> findByTinhTrang(String tinhTrang);
    List<BanSaoSach> findByViTri(String viTri);
    List<BanSaoSach> findByViTriIgnoreCase(String viTri);
    List<BanSaoSach> findByCodeStartingWithIgnoreCase(String prefix);
    long countByViTriIgnoreCaseAndTinhTrangNotIn(String viTri, Collection<String> excludedStatuses);
    long countBySach_IdAndTinhTrang(UUID sachId, String tinhTrang);
}
