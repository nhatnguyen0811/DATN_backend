package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.TacGiaRequest;
import com.thuvien.backend.dto.response.TacGiaResponse;
import com.thuvien.backend.entity.TacGia;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.TacGiaRepository;
import com.thuvien.backend.service.TacGiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TacGiaServiceImpl implements TacGiaService {

    private final TacGiaRepository tacGiaRepository;

    @Override
    public List<TacGiaResponse> findAll(String keyword) {
        List<TacGia> list = (keyword != null && !keyword.isBlank())
                ? tacGiaRepository.findByTenTacGiaContainingIgnoreCase(keyword.trim())
                : tacGiaRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public TacGiaResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public TacGiaResponse findByCode(String code) {
        TacGia entity = tacGiaRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tác giả với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public TacGiaResponse create(TacGiaRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        if (tacGiaRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã tác giả đã tồn tại: " + code);
        }
        TacGia entity = TacGia.builder()
                .code(code)
                .tenTacGia(request.getTenTacGia().trim())
                .ngaySinh(request.getNgaySinh())
                .quocTich(request.getQuocTich())
                .tieuSu(request.getTieuSu())
                .build();
        return toResponse(tacGiaRepository.save(entity));
    }

    @Override
    @Transactional
    public TacGiaResponse update(UUID id, TacGiaRequest request) {
        TacGia entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && tacGiaRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã tác giả đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        entity.setTenTacGia(request.getTenTacGia().trim());
        entity.setNgaySinh(request.getNgaySinh());
        entity.setQuocTich(request.getQuocTich());
        entity.setTieuSu(request.getTieuSu());
        return toResponse(tacGiaRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        tacGiaRepository.delete(getEntity(id));
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "TG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (tacGiaRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private TacGia getEntity(UUID id) {
        return tacGiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tác giả với ID: " + id));
    }

    private TacGiaResponse toResponse(TacGia entity) {
        return TacGiaResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenTacGia(entity.getTenTacGia())
                .ngaySinh(entity.getNgaySinh())
                .quocTich(entity.getQuocTich())
                .tieuSu(entity.getTieuSu())
                .build();
    }
}
