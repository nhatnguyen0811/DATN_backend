package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.DatTruocRequest;
import com.thuvien.backend.dto.response.DatTruocResponse;
import com.thuvien.backend.entity.BanDoc;
import com.thuvien.backend.entity.DatTruoc;
import com.thuvien.backend.entity.Sach;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.BanDocRepository;
import com.thuvien.backend.repository.DatTruocRepository;
import com.thuvien.backend.repository.SachRepository;
import com.thuvien.backend.service.DatTruocService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DatTruocServiceImpl implements DatTruocService {

    private static final Set<String> VALID_TRANG_THAI = Set.of("Đang chờ", "Đã nhận", "Đã hủy", "Hết hạn");

    private final DatTruocRepository datTruocRepository;
    private final BanDocRepository banDocRepository;
    private final SachRepository sachRepository;

    @Override
    public List<DatTruocResponse> findAll(UUID banDocId, String trangThai) {
        List<DatTruoc> list;
        if (banDocId != null) {
            list = datTruocRepository.findByBanDoc_Id(banDocId);
        } else if (trangThai != null && !trangThai.isBlank()) {
            list = datTruocRepository.findByTrangThai(trangThai.trim());
        } else {
            list = datTruocRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public DatTruocResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public DatTruocResponse findByCode(String code) {
        DatTruoc entity = datTruocRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu đặt trước với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public DatTruocResponse create(DatTruocRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : "DT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        if (datTruocRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã đặt trước đã tồn tại: " + code);
        }
        BanDoc banDoc = banDocRepository.findById(request.getBanDocId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bạn đọc: " + request.getBanDocId()));
        Sach sach = sachRepository.findById(request.getSachId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách: " + request.getSachId()));

        String trangThai = (request.getTrangThai() != null && !request.getTrangThai().isBlank())
                ? request.getTrangThai().trim() : "Đang chờ";
        validateTrangThai(trangThai);

        DatTruoc entity = DatTruoc.builder()
                .code(code)
                .banDoc(banDoc)
                .sach(sach)
                .ngayDat(request.getNgayDat())
                .hanNhan(request.getHanNhan())
                .trangThai(trangThai)
                .build();
        return toResponse(datTruocRepository.save(entity));
    }

    @Override
    @Transactional
    public DatTruocResponse update(UUID id, DatTruocRequest request) {
        DatTruoc entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && datTruocRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã đặt trước đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        if (request.getBanDocId() != null && !request.getBanDocId().equals(entity.getBanDoc().getId())) {
            BanDoc banDoc = banDocRepository.findById(request.getBanDocId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bạn đọc: " + request.getBanDocId()));
            entity.setBanDoc(banDoc);
        }
        if (request.getSachId() != null && !request.getSachId().equals(entity.getSach().getId())) {
            Sach sach = sachRepository.findById(request.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách: " + request.getSachId()));
            entity.setSach(sach);
        }
        if (request.getNgayDat() != null) {
            entity.setNgayDat(request.getNgayDat());
        }
        entity.setHanNhan(request.getHanNhan());
        if (request.getTrangThai() != null && !request.getTrangThai().isBlank()) {
            validateTrangThai(request.getTrangThai().trim());
            entity.setTrangThai(request.getTrangThai().trim());
        }
        return toResponse(datTruocRepository.save(entity));
    }

    @Override
    @Transactional
    public DatTruocResponse updateTrangThai(UUID id, String trangThai) {
        validateTrangThai(trangThai);
        DatTruoc entity = getEntity(id);
        entity.setTrangThai(trangThai);
        return toResponse(datTruocRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        datTruocRepository.delete(getEntity(id));
    }

    private void validateTrangThai(String trangThai) {
        if (!VALID_TRANG_THAI.contains(trangThai)) {
            throw new BusinessException("Trạng thái đặt trước không hợp lệ: " + trangThai);
        }
    }

    private DatTruoc getEntity(UUID id) {
        return datTruocRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu đặt trước với ID: " + id));
    }

    private DatTruocResponse toResponse(DatTruoc entity) {
        return DatTruocResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .banDocId(entity.getBanDoc().getId())
                .maBanDoc(entity.getBanDoc().getCode())
                .tenBanDoc(entity.getBanDoc().getHoTen())
                .sachId(entity.getSach().getId())
                .maSach(entity.getSach().getCode())
                .tenSach(entity.getSach().getTenSach())
                .ngayDat(entity.getNgayDat())
                .hanNhan(entity.getHanNhan())
                .trangThai(entity.getTrangThai())
                .build();
    }
}
