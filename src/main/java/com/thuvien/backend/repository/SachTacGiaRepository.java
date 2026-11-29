package com.thuvien.backend.repository;

import com.thuvien.backend.entity.SachTacGia;
import com.thuvien.backend.entity.SachTacGiaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SachTacGiaRepository extends JpaRepository<SachTacGia, SachTacGiaId> {
    List<SachTacGia> findBySach_Id(UUID sachId);
    void deleteBySach_Id(UUID sachId);
}
