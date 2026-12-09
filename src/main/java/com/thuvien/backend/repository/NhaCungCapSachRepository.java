package com.thuvien.backend.repository;

import com.thuvien.backend.entity.NhaCungCapSach;
import com.thuvien.backend.entity.NhaCungCapSachId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NhaCungCapSachRepository extends JpaRepository<NhaCungCapSach, NhaCungCapSachId> {
    List<NhaCungCapSach> findByNhaCungCap_Id(UUID nhaCungCapId);
    List<NhaCungCapSach> findBySach_Id(UUID sachId);
    boolean existsByNhaCungCap_IdAndSach_Id(UUID nhaCungCapId, UUID sachId);
    void deleteByNhaCungCap_Id(UUID nhaCungCapId);
    void deleteBySach_Id(UUID sachId);
}

