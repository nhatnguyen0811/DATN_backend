package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.NhaXuatBanRequest;
import com.thuvien.backend.dto.response.NhaXuatBanResponse;
import com.thuvien.backend.entity.NhaXuatBan;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.NhaXuatBanRepository;
import com.thuvien.backend.service.NhaXuatBanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NhaXuatBanServiceImpl implements NhaXuatBanService {

    private final NhaXuatBanRepository nhaXuatBanRepository;

    @Override
    public List<NhaXuatBanResponse> findAll(String keyword) {
        List<NhaXuatBan> list = (keyword != null && !keyword.isBlank())
                ? nhaXuatBanRepository.findByTenNxbContainingIgnoreCase(keyword.trim())
                : nhaXuatBanRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public NhaXuatBanResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public NhaXuatBanResponse findByCode(String code) {
        NhaXuatBan entity = nhaXuatBanRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà xuất bản với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public NhaXuatBanResponse create(NhaXuatBanRequest request) {
        String code = request.getCode().trim();
        if (nhaXuatBanRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã NXB đã tồn tại: " + code);
        }
        NhaXuatBan entity = NhaXuatBan.builder()
                .code(code)
                .tenNxb(request.getTenNxb().trim())
                .diaChi(request.getDiaChi())
                .soDienThoai(request.getSoDienThoai())
                .email(request.getEmail())
                .build();
        return toResponse(nhaXuatBanRepository.save(entity));
    }

    @Override
    @Transactional
    public NhaXuatBanResponse update(UUID id, NhaXuatBanRequest request) {
        NhaXuatBan entity = getEntity(id);
        String newCode = request.getCode().trim();
        if (!entity.getCode().equalsIgnoreCase(newCode) && nhaXuatBanRepository.existsByCodeIgnoreCase(newCode)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã NXB đã tồn tại: " + newCode);
        }
        entity.setCode(newCode);
        entity.setTenNxb(request.getTenNxb().trim());
        entity.setDiaChi(request.getDiaChi());
        entity.setSoDienThoai(request.getSoDienThoai());
        entity.setEmail(request.getEmail());
        return toResponse(nhaXuatBanRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        nhaXuatBanRepository.delete(getEntity(id));
    }

    private NhaXuatBan getEntity(UUID id) {
        return nhaXuatBanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà xuất bản với ID: " + id));
    }

    private NhaXuatBanResponse toResponse(NhaXuatBan entity) {
        return NhaXuatBanResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenNxb(entity.getTenNxb())
                .diaChi(entity.getDiaChi())
                .soDienThoai(entity.getSoDienThoai())
                .email(entity.getEmail())
                .build();
    }
}
