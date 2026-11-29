package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.TraSachRequest;
import com.thuvien.backend.dto.request.UpdatePhieuTraRequest;
import com.thuvien.backend.dto.response.PhieuTraResponse;
import com.thuvien.backend.entity.ChiTietMuon;
import com.thuvien.backend.entity.NhanVien;
import com.thuvien.backend.entity.PhieuTra;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.ChiTietMuonRepository;
import com.thuvien.backend.repository.NhanVienRepository;
import com.thuvien.backend.repository.PhieuTraRepository;
import com.thuvien.backend.repository.ThongKeRepository;
import com.thuvien.backend.service.PhieuTraService;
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
public class PhieuTraServiceImpl implements PhieuTraService {

    private static final Set<String> VALID_TRA_STATES = Set.of("Đã trả", "Mất", "Hư hỏng");

    private final PhieuTraRepository phieuTraRepository;
    private final ChiTietMuonRepository chiTietMuonRepository;
    private final NhanVienRepository nhanVienRepository;
    private final ThongKeRepository thongKeRepository;

    @Override
    public List<PhieuTraResponse> findAll(UUID phieuMuonId) {
        List<PhieuTra> list = (phieuMuonId != null)
                ? phieuTraRepository.findByPhieuMuon_Id(phieuMuonId)
                : phieuTraRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public PhieuTraResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public PhieuTraResponse findByCode(String code) {
        PhieuTra entity = phieuTraRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu trả với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void traSach(TraSachRequest request) {
        String trangThaiTra = (request.getTrangThaiTra() != null && !request.getTrangThaiTra().isBlank())
                ? request.getTrangThaiTra().trim() : "Đã trả";

        if (!VALID_TRA_STATES.contains(trangThaiTra)) {
            throw new BusinessException("Trạng thái trả không hợp lệ: " + trangThaiTra);
        }

        String maPhieuTra = (request.getCode() != null && !request.getCode().isBlank()) ? request.getCode().trim() : null;
        if (maPhieuTra != null && phieuTraRepository.existsByCodeIgnoreCase(maPhieuTra)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu trả đã tồn tại: " + maPhieuTra);
        }

        if ("Đã trả".equals(trangThaiTra)) {
            thongKeRepository.callSpTraSach(request.getChiTietMuonId(), request.getNhanVienId(), request.getGhiChu(), maPhieuTra);
            return;
        }

        ChiTietMuon ct = chiTietMuonRepository.findById(request.getChiTietMuonId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết mượn: " + request.getChiTietMuonId()));
        if (!"Chưa trả".equals(ct.getTrangThaiTra())) {
            throw new BusinessException("Chi tiết mượn này đã được xử lý trả trước đó.");
        }
        NhanVien nv = nhanVienRepository.findById(request.getNhanVienId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + request.getNhanVienId()));

        String code = maPhieuTra != null ? maPhieuTra : "PT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PhieuTra phieuTra = PhieuTra.builder()
                .code(code)
                .phieuMuon(ct.getPhieuMuon())
                .nhanVien(nv)
                .ngayTra(LocalDate.now())
                .ghiChu(request.getGhiChu())
                .build();
        phieuTraRepository.save(phieuTra);

        ct.setTrangThaiTra(trangThaiTra);
        ct.setNgayTraThucTe(LocalDate.now());
        chiTietMuonRepository.save(ct);
    }

    @Override
    @Transactional
    public PhieuTraResponse update(UUID id, UpdatePhieuTraRequest request) {
        PhieuTra entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && phieuTraRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu trả đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        if (request.getNgayTra() != null) {
            entity.setNgayTra(request.getNgayTra());
        }
        entity.setGhiChu(request.getGhiChu());
        return toResponse(phieuTraRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        phieuTraRepository.delete(getEntity(id));
    }

    private PhieuTra getEntity(UUID id) {
        return phieuTraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu trả với ID: " + id));
    }

    private PhieuTraResponse toResponse(PhieuTra entity) {
        return PhieuTraResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .phieuMuonId(entity.getPhieuMuon().getId())
                .maPhieu(entity.getPhieuMuon().getCode())
                .nhanVienId(entity.getNhanVien().getId())
                .tenNhanVien(entity.getNhanVien().getHoTen())
                .ngayTra(entity.getNgayTra())
                .ghiChu(entity.getGhiChu())
                .build();
    }
}
