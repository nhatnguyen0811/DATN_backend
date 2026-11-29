package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.LapPhieuMuonRequest;
import com.thuvien.backend.dto.request.UpdatePhieuMuonRequest;
import com.thuvien.backend.dto.response.ChiTietMuonResponse;
import com.thuvien.backend.dto.response.PhieuMuonResponse;
import com.thuvien.backend.entity.ChiTietMuon;
import com.thuvien.backend.entity.PhieuMuon;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.ChiTietMuonRepository;
import com.thuvien.backend.repository.PhieuMuonRepository;
import com.thuvien.backend.repository.ThongKeRepository;
import com.thuvien.backend.service.PhieuMuonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhieuMuonServiceImpl implements PhieuMuonService {

    private static final Set<String> VALID_TRANG_THAI = Set.of("Đang mượn", "Đã trả", "Quá hạn", "Đã hủy");

    private final PhieuMuonRepository phieuMuonRepository;
    private final ChiTietMuonRepository chiTietMuonRepository;
    private final ThongKeRepository thongKeRepository;

    @Override
    public List<PhieuMuonResponse> findAll(UUID banDocId, String trangThai) {
        List<PhieuMuon> list;
        if (banDocId != null) {
            list = phieuMuonRepository.findByBanDoc_Id(banDocId);
        } else if (trangThai != null && !trangThai.isBlank()) {
            list = phieuMuonRepository.findByTrangThai(trangThai.trim());
        } else {
            list = phieuMuonRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public PhieuMuonResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public PhieuMuonResponse findByCode(String code) {
        PhieuMuon entity = phieuMuonRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public PhieuMuonResponse lapPhieuMuon(LapPhieuMuonRequest request) {
        String maPhieu = (request.getCode() != null && !request.getCode().isBlank()) ? request.getCode().trim() : null;
        if (maPhieu != null && phieuMuonRepository.existsByCodeIgnoreCase(maPhieu)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu mượn đã tồn tại: " + maPhieu);
        }
        int soNgay = request.getSoNgayMuon() != null ? request.getSoNgayMuon() : 14;
        String danhSach = request.getDanhSachBanSaoId().stream()
                .distinct()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        UUID phieuMuonId = thongKeRepository.callSpLapPhieuMuon(
                request.getBanDocId(),
                request.getNhanVienId(),
                soNgay,
                danhSach,
                maPhieu
        );
        return toResponse(getEntity(phieuMuonId));
    }

    @Override
    @Transactional
    public PhieuMuonResponse update(UUID id, UpdatePhieuMuonRequest request) {
        PhieuMuon entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && phieuMuonRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu mượn đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        if (request.getHanTra().isBefore(entity.getNgayMuon())) {
            throw new BusinessException("Hạn trả phải lớn hơn hoặc bằng ngày mượn (" + entity.getNgayMuon() + ").");
        }
        entity.setHanTra(request.getHanTra());
        if (request.getTrangThai() != null && !request.getTrangThai().isBlank()) {
            String tt = request.getTrangThai().trim();
            if (!VALID_TRANG_THAI.contains(tt)) {
                throw new BusinessException("Trạng thái phiếu mượn không hợp lệ: " + tt);
            }
            entity.setTrangThai(tt);
        }
        return toResponse(phieuMuonRepository.save(entity));
    }

    @Override
    @Transactional
    public PhieuMuonResponse huyPhieuMuon(UUID id) {
        PhieuMuon entity = getEntity(id);
        if ("Đã trả".equals(entity.getTrangThai()) || "Đã hủy".equals(entity.getTrangThai())) {
            throw new BusinessException("Không thể hủy phiếu mượn ở trạng thái: " + entity.getTrangThai());
        }
        entity.setTrangThai("Đã hủy");
        return toResponse(phieuMuonRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        PhieuMuon entity = getEntity(id);
        if (!"Đã hủy".equals(entity.getTrangThai())) {
            throw new BusinessException("Chỉ được xóa phiếu mượn ở trạng thái Đã hủy.");
        }
        chiTietMuonRepository.deleteByPhieuMuon_Id(entity.getId());
        phieuMuonRepository.delete(entity);
    }

    private PhieuMuon getEntity(UUID id) {
        return phieuMuonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn với ID: " + id));
    }

    private PhieuMuonResponse toResponse(PhieuMuon entity) {
        List<ChiTietMuonResponse> details = chiTietMuonRepository.findByPhieuMuon_Id(entity.getId())
                .stream().map(this::toDetailResponse).toList();

        return PhieuMuonResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .banDocId(entity.getBanDoc().getId())
                .maBanDoc(entity.getBanDoc().getCode())
                .tenBanDoc(entity.getBanDoc().getHoTen())
                .nhanVienId(entity.getNhanVien().getId())
                .tenNhanVien(entity.getNhanVien().getHoTen())
                .ngayMuon(entity.getNgayMuon())
                .hanTra(entity.getHanTra())
                .trangThai(entity.getTrangThai())
                .chiTietMuons(details)
                .build();
    }

    private ChiTietMuonResponse toDetailResponse(ChiTietMuon ct) {
        return ChiTietMuonResponse.builder()
                .id(ct.getId())
                .code(ct.getCode())
                .phieuMuonId(ct.getPhieuMuon().getId())
                .banSaoSachId(ct.getBanSaoSach().getId())
                .maBanSao(ct.getBanSaoSach().getCode())
                .maVach(ct.getBanSaoSach().getMaVach())
                .sachId(ct.getBanSaoSach().getSach().getId())
                .tenSach(ct.getBanSaoSach().getSach().getTenSach())
                .ngayTraThucTe(ct.getNgayTraThucTe())
                .trangThaiTra(ct.getTrangThaiTra())
                .build();
    }
}
