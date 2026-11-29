package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.TacGiaRequest;
import com.thuvien.backend.dto.response.TacGiaResponse;

import java.util.List;
import java.util.UUID;

public interface TacGiaService {
    List<TacGiaResponse> findAll(String keyword);
    TacGiaResponse findById(UUID id);
    TacGiaResponse findByCode(String code);
    TacGiaResponse create(TacGiaRequest request);
    TacGiaResponse update(UUID id, TacGiaRequest request);
    void delete(UUID id);
}
