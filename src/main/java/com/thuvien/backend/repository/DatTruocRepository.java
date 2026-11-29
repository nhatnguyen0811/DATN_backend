package com.thuvien.backend.repository;

import com.thuvien.backend.entity.DatTruoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DatTruocRepository extends JpaRepository<DatTruoc, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<DatTruoc> findByCodeIgnoreCase(String code);
    List<DatTruoc> findByBanDoc_Id(UUID banDocId);
    List<DatTruoc> findBySach_Id(UUID sachId);
    List<DatTruoc> findByTrangThai(String trangThai);
}
