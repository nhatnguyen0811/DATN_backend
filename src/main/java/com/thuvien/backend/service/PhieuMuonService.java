package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.LapPhieuMuonRequest;
import com.thuvien.backend.dto.request.UpdatePhieuMuonRequest;
import com.thuvien.backend.dto.response.PhieuMuonResponse;

import java.util.List;
import java.util.UUID;

public interface PhieuMuonService {
    List<PhieuMuonResponse> findAll(UUID banDocId, String trangThai);
    PhieuMuonResponse findById(UUID id);
    PhieuMuonResponse findByCode(String code);
    PhieuMuonResponse lapPhieuMuon(LapPhieuMuonRequest request);
    PhieuMuonResponse update(UUID id, UpdatePhieuMuonRequest request);
    PhieuMuonResponse huyPhieuMuon(UUID id);
    void delete(UUID id);
}
