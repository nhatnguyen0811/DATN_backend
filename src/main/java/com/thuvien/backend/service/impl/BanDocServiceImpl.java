package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.BanDocRequest;
import com.thuvien.backend.dto.response.BanDocResponse;
import com.thuvien.backend.entity.BanDoc;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.BanDocRepository;
import com.thuvien.backend.service.BanDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BanDocServiceImpl implements BanDocService {

    private static final Set<String> VALID_TRANG_THAI = Set.of("Hoạt động", "Khóa", "Hết hạn");

    private final BanDocRepository banDocRepository;

    @Override
    public List<BanDocResponse> findAll(String keyword, String trangThai) {
        List<BanDoc> list;
        if (keyword != null && !keyword.isBlank()) {
            list = banDocRepository.findByHoTenContainingIgnoreCase(keyword.trim());
        } else if (trangThai != null && !trangThai.isBlank()) {
            list = banDocRepository.findByTrangThai(trangThai.trim());
        } else {
            list = banDocRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public BanDocResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public BanDocResponse findByCode(String code) {
        BanDoc entity = banDocRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bạn đọc với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public BanDocResponse create(BanDocRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        if (banDocRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã bạn đọc đã tồn tại: " + code);
        }
        String trangThai = (request.getTrangThai() != null && !request.getTrangThai().isBlank())
                ? request.getTrangThai().trim() : "Hoạt động";
        validateTrangThai(trangThai);
        LocalDate ngayDangKy = request.getNgayDangKy() != null ? request.getNgayDangKy() : LocalDate.now();
        validateDates(request.getNgaySinh(), ngayDangKy, request.getNgayHetHan());

        BanDoc entity = BanDoc.builder()
                .code(code)
                .hoTen(request.getHoTen().trim())
                .ngaySinh(request.getNgaySinh())
                .gioiTinh(request.getGioiTinh())
                .diaChi(request.getDiaChi())
                .soDienThoai(blankToNull(request.getSoDienThoai()))
                .email(blankToNull(request.getEmail()))
                .ngayDangKy(ngayDangKy)
                .ngayHetHan(request.getNgayHetHan())
                .trangThai(trangThai)
                .build();
        return toResponse(banDocRepository.save(entity));
    }

    @Override
    @Transactional
    public BanDocResponse update(UUID id, BanDocRequest request) {
        BanDoc entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && banDocRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã bạn đọc đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        LocalDate ngayDangKy = request.getNgayDangKy() != null ? request.getNgayDangKy() : entity.getNgayDangKy();
        validateDates(request.getNgaySinh(), ngayDangKy, request.getNgayHetHan());

        entity.setHoTen(request.getHoTen().trim());
        entity.setNgaySinh(request.getNgaySinh());
        entity.setGioiTinh(request.getGioiTinh());
        entity.setDiaChi(request.getDiaChi());
        entity.setSoDienThoai(blankToNull(request.getSoDienThoai()));
        entity.setEmail(blankToNull(request.getEmail()));
        entity.setNgayDangKy(ngayDangKy);
        entity.setNgayHetHan(request.getNgayHetHan());
        if (request.getTrangThai() != null && !request.getTrangThai().isBlank()) {
            validateTrangThai(request.getTrangThai().trim());
            entity.setTrangThai(request.getTrangThai().trim());
        }
        return toResponse(banDocRepository.save(entity));
    }

    @Override
    @Transactional
    public BanDocResponse updateTrangThai(UUID id, String trangThai) {
        validateTrangThai(trangThai);
        BanDoc entity = getEntity(id);
        entity.setTrangThai(trangThai);
        return toResponse(banDocRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        banDocRepository.delete(getEntity(id));
    }

    private String generateUniqueCode() {
        String generated;
        do {
            generated = "BD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (banDocRepository.existsByCodeIgnoreCase(generated));
        return generated;
    }

    private void validateDates(LocalDate ngaySinh, LocalDate ngayDangKy, LocalDate ngayHetHan) {
        if (ngaySinh != null && !ngaySinh.isBefore(LocalDate.now())) {
            throw new BusinessException("Ngày sinh phải nhỏ hơn ngày hiện tại.");
        }
        if (ngayHetHan != null && ngayDangKy != null && ngayHetHan.isBefore(ngayDangKy)) {
            throw new BusinessException("Ngày hết hạn thẻ phải lớn hơn hoặc bằng ngày đăng ký (" + ngayDangKy + ").");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private void validateTrangThai(String trangThai) {
        if (!VALID_TRANG_THAI.contains(trangThai)) {
            throw new BusinessException("Trạng thái bạn đọc không hợp lệ: " + trangThai);
        }
    }

    private BanDoc getEntity(UUID id) {
        return banDocRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bạn đọc với ID: " + id));
    }

    private BanDocResponse toResponse(BanDoc entity) {
        return BanDocResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .hoTen(entity.getHoTen())
                .ngaySinh(entity.getNgaySinh())
                .gioiTinh(entity.getGioiTinh())
                .diaChi(entity.getDiaChi())
                .soDienThoai(entity.getSoDienThoai())
                .email(entity.getEmail())
                .ngayDangKy(entity.getNgayDangKy())
                .ngayHetHan(entity.getNgayHetHan())
                .trangThai(entity.getTrangThai())
                .build();
    }
}
