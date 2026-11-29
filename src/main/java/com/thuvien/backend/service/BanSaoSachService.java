package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.BanSaoSachRequest;
import com.thuvien.backend.dto.response.BanSaoSachResponse;

import java.util.List;
import java.util.UUID;

public interface BanSaoSachService {
    List<BanSaoSachResponse> findAll(UUID sachId, String tinhTrang);
    BanSaoSachResponse findById(UUID id);
    BanSaoSachResponse findByCode(String code);
    BanSaoSachResponse findByMaVach(String maVach);
    BanSaoSachResponse create(BanSaoSachRequest request);
    BanSaoSachResponse update(UUID id, BanSaoSachRequest request);
    void delete(UUID id);
}
