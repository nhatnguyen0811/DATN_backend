package com.thuvien.backend.repository;

import com.thuvien.backend.entity.TacGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TacGiaRepository extends JpaRepository<TacGia, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<TacGia> findByCodeIgnoreCase(String code);
    List<TacGia> findByTenTacGiaContainingIgnoreCase(String keyword);
}
