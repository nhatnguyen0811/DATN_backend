package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.NhanVienRequest;
import com.thuvien.backend.dto.response.NhanVienResponse;
import com.thuvien.backend.entity.NhanVien;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.NhanVienRepository;
import com.thuvien.backend.service.NhanVienService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NhanVienServiceImpl implements NhanVienService {

    private final NhanVienRepository nhanVienRepository;

    @Override
    public List<NhanVienResponse> findAll(String keyword) {
        List<NhanVien> list = (keyword != null && !keyword.isBlank())
                ? nhanVienRepository.findByHoTenContainingIgnoreCase(keyword.trim())
                : nhanVienRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public NhanVienResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public NhanVienResponse findByCode(String code) {
        NhanVien entity = nhanVienRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public NhanVienResponse create(NhanVienRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        if (nhanVienRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã nhân viên đã tồn tại: " + code);
        }
        NhanVien entity = NhanVien.builder()
                .code(code)
                .hoTen(request.getHoTen().trim())
                .ngaySinh(request.getNgaySinh())
                .gioiTinh(request.getGioiTinh())
                .soDienThoai(blankToNull(request.getSoDienThoai()))
                .email(blankToNull(request.getEmail()))
                .diaChi(request.getDiaChi())
                .chucVu(request.getChucVu())
                .ngayVaoLam(request.getNgayVaoLam())
                .build();
        return toResponse(nhanVienRepository.save(entity));
    }

    @Override
    @Transactional
    public NhanVienResponse update(UUID id, NhanVienRequest request) {
        NhanVien entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && nhanVienRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã nhân viên đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        entity.setHoTen(request.getHoTen().trim());
        entity.setNgaySinh(request.getNgaySinh());
        entity.setGioiTinh(request.getGioiTinh());
        entity.setSoDienThoai(blankToNull(request.getSoDienThoai()));
        entity.setEmail(blankToNull(request.getEmail()));
        entity.setDiaChi(request.getDiaChi());
        entity.setChucVu(request.getChucVu());
        entity.setNgayVaoLam(request.getNgayVaoLam());
        return toResponse(nhanVienRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        nhanVienRepository.delete(getEntity(id));
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "NV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (nhanVienRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private String blankToNull(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }

    private NhanVien getEntity(UUID id) {
        return nhanVienRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + id));
    }

    private NhanVienResponse toResponse(NhanVien entity) {
        return NhanVienResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .hoTen(entity.getHoTen())
                .ngaySinh(entity.getNgaySinh())
                .gioiTinh(entity.getGioiTinh())
                .soDienThoai(entity.getSoDienThoai())
                .email(entity.getEmail())
                .diaChi(entity.getDiaChi())
                .chucVu(entity.getChucVu())
                .ngayVaoLam(entity.getNgayVaoLam())
                .build();
    }
}
