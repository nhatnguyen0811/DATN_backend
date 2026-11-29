package com.thuvien.backend.repository;

import com.thuvien.backend.entity.Sach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SachRepository extends JpaRepository<Sach, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<Sach> findByCodeIgnoreCase(String code);
    Optional<Sach> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);
    List<Sach> findByTenSachContainingIgnoreCaseOrCodeContainingIgnoreCaseOrIsbnContainingIgnoreCase(
            String tenSach, String code, String isbn);
    List<Sach> findByTheLoai_Id(UUID theLoaiId);
}
