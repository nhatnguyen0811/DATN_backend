package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.PhieuPhatRequest;
import com.thuvien.backend.dto.response.PhieuPhatResponse;

import java.util.List;
import java.util.UUID;

public interface PhieuPhatService {
    List<PhieuPhatResponse> findAll(String trangThai);
    PhieuPhatResponse findById(UUID id);
    PhieuPhatResponse findByCode(String code);
    PhieuPhatResponse create(PhieuPhatRequest request);
    PhieuPhatResponse update(UUID id, PhieuPhatRequest request);
    PhieuPhatResponse thanhToan(UUID id);
    PhieuPhatResponse mienPhat(UUID id);
    void delete(UUID id);
}
