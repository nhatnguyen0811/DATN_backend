package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.NhaXuatBanRequest;
import com.thuvien.backend.dto.response.NhaXuatBanResponse;

import java.util.List;
import java.util.UUID;

public interface NhaXuatBanService {
    List<NhaXuatBanResponse> findAll(String keyword);
    NhaXuatBanResponse findById(UUID id);
    NhaXuatBanResponse findByCode(String code);
    NhaXuatBanResponse create(NhaXuatBanRequest request);
    NhaXuatBanResponse update(UUID id, NhaXuatBanRequest request);
    void delete(UUID id);
}
