package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.BanDocRequest;
import com.thuvien.backend.dto.response.BanDocResponse;

import java.util.List;
import java.util.UUID;

public interface BanDocService {
    List<BanDocResponse> findAll(String keyword, String trangThai);
    BanDocResponse findById(UUID id);
    BanDocResponse findByCode(String code);
    BanDocResponse create(BanDocRequest request);
    BanDocResponse update(UUID id, BanDocRequest request);
    BanDocResponse updateTrangThai(UUID id, String trangThai);
    void delete(UUID id);
}
