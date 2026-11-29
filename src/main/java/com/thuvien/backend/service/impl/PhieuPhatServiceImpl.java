package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.PhieuPhatRequest;
import com.thuvien.backend.dto.response.PhieuPhatResponse;
import com.thuvien.backend.entity.ChiTietMuon;
import com.thuvien.backend.entity.PhieuPhat;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.ChiTietMuonRepository;
import com.thuvien.backend.repository.PhieuPhatRepository;
import com.thuvien.backend.service.PhieuPhatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhieuPhatServiceImpl implements PhieuPhatService {

    private final PhieuPhatRepository phieuPhatRepository;
    private final ChiTietMuonRepository chiTietMuonRepository;

    @Override
    public List<PhieuPhatResponse> findAll(String trangThai) {
        List<PhieuPhat> list = (trangThai != null && !trangThai.isBlank())
                ? phieuPhatRepository.findByTrangThai(trangThai.trim())
                : phieuPhatRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public PhieuPhatResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public PhieuPhatResponse findByCode(String code) {
        PhieuPhat entity = phieuPhatRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu phạt với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public PhieuPhatResponse create(PhieuPhatRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : "PP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        if (phieuPhatRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu phạt đã tồn tại: " + code);
        }
        ChiTietMuon chiTiet = chiTietMuonRepository.findById(request.getChiTietMuonId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết mượn: " + request.getChiTietMuonId()));

        PhieuPhat entity = PhieuPhat.builder()
                .code(code)
                .chiTietMuon(chiTiet)
                .lyDo(request.getLyDo().trim())
                .soTien(request.getSoTien())
                .ngayLap(request.getNgayLap())
                .trangThai("Chưa thanh toán")
                .build();
        return toResponse(phieuPhatRepository.save(entity));
    }

    @Override
    @Transactional
    public PhieuPhatResponse update(UUID id, PhieuPhatRequest request) {
        PhieuPhat entity = getEntity(id);
        if (!"Chưa thanh toán".equals(entity.getTrangThai())) {
            throw new BusinessException("Chỉ được chỉnh sửa phiếu phạt ở trạng thái Chưa thanh toán.");
        }
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && phieuPhatRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu phạt đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        if (request.getChiTietMuonId() != null && !request.getChiTietMuonId().equals(entity.getChiTietMuon().getId())) {
            ChiTietMuon chiTiet = chiTietMuonRepository.findById(request.getChiTietMuonId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết mượn: " + request.getChiTietMuonId()));
            entity.setChiTietMuon(chiTiet);
        }
        entity.setLyDo(request.getLyDo().trim());
        entity.setSoTien(request.getSoTien());
        if (request.getNgayLap() != null) {
            entity.setNgayLap(request.getNgayLap());
        }
        return toResponse(phieuPhatRepository.save(entity));
    }

    @Override
    @Transactional
    public PhieuPhatResponse thanhToan(UUID id) {
        PhieuPhat entity = getEntity(id);
        if (!"Chưa thanh toán".equals(entity.getTrangThai())) {
            throw new BusinessException("Phiếu phạt không ở trạng thái Chưa thanh toán.");
        }
        entity.setTrangThai("Đã thanh toán");
        return toResponse(phieuPhatRepository.save(entity));
    }

    @Override
    @Transactional
    public PhieuPhatResponse mienPhat(UUID id) {
        PhieuPhat entity = getEntity(id);
        if (!"Chưa thanh toán".equals(entity.getTrangThai())) {
            throw new BusinessException("Phiếu phạt không ở trạng thái Chưa thanh toán.");
        }
        entity.setTrangThai("Miễn");
        return toResponse(phieuPhatRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        PhieuPhat entity = getEntity(id);
        if ("Đã thanh toán".equals(entity.getTrangThai())) {
            throw new BusinessException("Không thể xóa phiếu phạt đã thanh toán.");
        }
        phieuPhatRepository.delete(entity);
    }

    private PhieuPhat getEntity(UUID id) {
        return phieuPhatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu phạt với ID: " + id));
    }

    private PhieuPhatResponse toResponse(PhieuPhat entity) {
        return PhieuPhatResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .chiTietMuonId(entity.getChiTietMuon().getId())
                .maChiTiet(entity.getChiTietMuon().getCode())
                .lyDo(entity.getLyDo())
                .soTien(entity.getSoTien())
                .ngayLap(entity.getNgayLap())
                .trangThai(entity.getTrangThai())
                .build();
    }
}
