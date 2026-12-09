package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.KeSachRequest;
import com.thuvien.backend.dto.response.KeSachResponse;

import java.util.List;
import java.util.UUID;

public interface KeSachService {
    List<KeSachResponse> findAll();
    KeSachResponse findById(UUID id);
    KeSachResponse findByCode(String code);
    KeSachResponse create(KeSachRequest request);
    KeSachResponse update(UUID id, KeSachRequest request);
    void delete(UUID id);
}

