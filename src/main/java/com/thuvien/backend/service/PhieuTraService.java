package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.TraSachRequest;
import com.thuvien.backend.dto.request.UpdatePhieuTraRequest;
import com.thuvien.backend.dto.response.PhieuTraResponse;

import java.util.List;
import java.util.UUID;

public interface PhieuTraService {
    List<PhieuTraResponse> findAll(UUID phieuMuonId);
    PhieuTraResponse findById(UUID id);
    PhieuTraResponse findByCode(String code);
    void traSach(TraSachRequest request);
    PhieuTraResponse update(UUID id, UpdatePhieuTraRequest request);
    void delete(UUID id);
}
