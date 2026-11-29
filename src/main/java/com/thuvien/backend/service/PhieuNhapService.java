package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.PhieuNhapRequest;
import com.thuvien.backend.dto.response.PhieuNhapResponse;

import java.util.List;
import java.util.UUID;

public interface PhieuNhapService {
    List<PhieuNhapResponse> findAll(UUID nhaCungCapId);
    PhieuNhapResponse findById(UUID id);
    PhieuNhapResponse findByCode(String code);
    PhieuNhapResponse create(PhieuNhapRequest request);
    PhieuNhapResponse update(UUID id, PhieuNhapRequest request);
    void delete(UUID id);
}
