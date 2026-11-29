package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.DatTruocRequest;
import com.thuvien.backend.dto.response.DatTruocResponse;

import java.util.List;
import java.util.UUID;

public interface DatTruocService {
    List<DatTruocResponse> findAll(UUID banDocId, String trangThai);
    DatTruocResponse findById(UUID id);
    DatTruocResponse findByCode(String code);
    DatTruocResponse create(DatTruocRequest request);
    DatTruocResponse update(UUID id, DatTruocRequest request);
    DatTruocResponse updateTrangThai(UUID id, String trangThai);
    void delete(UUID id);
}
