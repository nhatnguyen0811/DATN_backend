package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.NhaCungCapRequest;
import com.thuvien.backend.dto.response.NhaCungCapResponse;

import java.util.List;
import java.util.UUID;

public interface NhaCungCapService {
    List<NhaCungCapResponse> findAll(String keyword);
    NhaCungCapResponse findById(UUID id);
    NhaCungCapResponse findByCode(String code);
    NhaCungCapResponse create(NhaCungCapRequest request);
    NhaCungCapResponse update(UUID id, NhaCungCapRequest request);
    void delete(UUID id);
}
