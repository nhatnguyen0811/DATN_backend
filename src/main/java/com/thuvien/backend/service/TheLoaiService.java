package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.TheLoaiRequest;
import com.thuvien.backend.dto.response.TheLoaiResponse;

import java.util.List;
import java.util.UUID;

public interface TheLoaiService {
    List<TheLoaiResponse> findAll();
    TheLoaiResponse findById(UUID id);
    TheLoaiResponse findByCode(String code);
    TheLoaiResponse create(TheLoaiRequest request);
    TheLoaiResponse update(UUID id, TheLoaiRequest request);
    void delete(UUID id);
}
