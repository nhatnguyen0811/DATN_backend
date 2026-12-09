package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.TheLoaiRequest;
import com.thuvien.backend.dto.response.TheLoaiResponse;
import com.thuvien.backend.entity.TheLoai;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.TheLoaiRepository;
import com.thuvien.backend.service.TheLoaiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TheLoaiServiceImpl implements TheLoaiService {

    private final TheLoaiRepository theLoaiRepository;

    @Override
    public List<TheLoaiResponse> findAll() {
        return theLoaiRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public TheLoaiResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public TheLoaiResponse findByCode(String code) {
        TheLoai entity = theLoaiRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thể loại với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public TheLoaiResponse create(TheLoaiRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        String ten = request.getTenTheLoai().trim();
        if (theLoaiRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã thể loại đã tồn tại: " + code);
        }
        if (theLoaiRepository.existsByTenTheLoaiIgnoreCase(ten)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Tên thể loại đã tồn tại.");
        }
        TheLoai entity = TheLoai.builder()
                .code(code)
                .tenTheLoai(ten)
                .moTa(request.getMoTa())
                .build();
        return toResponse(theLoaiRepository.save(entity));
    }

    @Override
    @Transactional
    public TheLoaiResponse update(UUID id, TheLoaiRequest request) {
        TheLoai entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && theLoaiRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã thể loại đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        String newTen = request.getTenTheLoai().trim();
        if (!entity.getTenTheLoai().equalsIgnoreCase(newTen) && theLoaiRepository.existsByTenTheLoaiIgnoreCase(newTen)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Tên thể loại đã tồn tại.");
        }
        entity.setTenTheLoai(newTen);
        entity.setMoTa(request.getMoTa());
        return toResponse(theLoaiRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        theLoaiRepository.delete(getEntity(id));
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "TL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (theLoaiRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private TheLoai getEntity(UUID id) {
        return theLoaiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thể loại với ID: " + id));
    }

    private TheLoaiResponse toResponse(TheLoai entity) {
        return TheLoaiResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenTheLoai(entity.getTenTheLoai())
                .moTa(entity.getMoTa())
                .build();
    }
}
