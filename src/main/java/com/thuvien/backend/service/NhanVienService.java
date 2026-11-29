package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.NhanVienRequest;
import com.thuvien.backend.dto.response.NhanVienResponse;

import java.util.List;
import java.util.UUID;

public interface NhanVienService {
    List<NhanVienResponse> findAll(String keyword);
    NhanVienResponse findById(UUID id);
    NhanVienResponse findByCode(String code);
    NhanVienResponse create(NhanVienRequest request);
    NhanVienResponse update(UUID id, NhanVienRequest request);
    void delete(UUID id);
}
