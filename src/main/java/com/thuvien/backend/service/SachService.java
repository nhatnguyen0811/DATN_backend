package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.SachRequest;
import com.thuvien.backend.dto.response.SachResponse;

import java.util.List;
import java.util.UUID;

public interface SachService {
    List<SachResponse> findAll(UUID nhaCungCapId);
    List<SachResponse> search(String tuKhoa);
    SachResponse findById(UUID id);
    SachResponse findByCode(String code);
    SachResponse create(SachRequest request);
    SachResponse update(UUID id, SachRequest request);
    void delete(UUID id);
}
