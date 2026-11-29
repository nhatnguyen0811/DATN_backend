package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.NhaCungCapRequest;
import com.thuvien.backend.dto.response.NhaCungCapResponse;
import com.thuvien.backend.entity.NhaCungCap;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.NhaCungCapRepository;
import com.thuvien.backend.service.NhaCungCapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NhaCungCapServiceImpl implements NhaCungCapService {

    private final NhaCungCapRepository nhaCungCapRepository;

    @Override
    public List<NhaCungCapResponse> findAll(String keyword) {
        List<NhaCungCap> list = (keyword != null && !keyword.isBlank())
                ? nhaCungCapRepository.findByTenNccContainingIgnoreCase(keyword.trim())
                : nhaCungCapRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public NhaCungCapResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public NhaCungCapResponse findByCode(String code) {
        NhaCungCap entity = nhaCungCapRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public NhaCungCapResponse create(NhaCungCapRequest request) {
        String code = request.getCode().trim();
        if (nhaCungCapRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã nhà cung cấp đã tồn tại: " + code);
        }
        NhaCungCap entity = NhaCungCap.builder()
                .code(code)
                .tenNcc(request.getTenNcc().trim())
                .diaChi(request.getDiaChi())
                .soDienThoai(request.getSoDienThoai())
                .email(request.getEmail())
                .build();
        return toResponse(nhaCungCapRepository.save(entity));
    }

    @Override
    @Transactional
    public NhaCungCapResponse update(UUID id, NhaCungCapRequest request) {
        NhaCungCap entity = getEntity(id);
        String newCode = request.getCode().trim();
        if (!entity.getCode().equalsIgnoreCase(newCode) && nhaCungCapRepository.existsByCodeIgnoreCase(newCode)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã nhà cung cấp đã tồn tại: " + newCode);
        }
        entity.setCode(newCode);
        entity.setTenNcc(request.getTenNcc().trim());
        entity.setDiaChi(request.getDiaChi());
        entity.setSoDienThoai(request.getSoDienThoai());
        entity.setEmail(request.getEmail());
        return toResponse(nhaCungCapRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        nhaCungCapRepository.delete(getEntity(id));
    }

    private NhaCungCap getEntity(UUID id) {
        return nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp với ID: " + id));
    }

    private NhaCungCapResponse toResponse(NhaCungCap entity) {
        return NhaCungCapResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenNcc(entity.getTenNcc())
                .diaChi(entity.getDiaChi())
                .soDienThoai(entity.getSoDienThoai())
                .email(entity.getEmail())
                .build();
    }
}
