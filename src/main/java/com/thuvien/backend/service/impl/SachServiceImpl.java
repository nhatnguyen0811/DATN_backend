package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.SachRequest;
import com.thuvien.backend.dto.response.SachResponse;
import com.thuvien.backend.entity.*;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.*;
import com.thuvien.backend.service.SachService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SachServiceImpl implements SachService {

    private final SachRepository sachRepository;
    private final TheLoaiRepository theLoaiRepository;
    private final NhaXuatBanRepository nhaXuatBanRepository;
    private final TacGiaRepository tacGiaRepository;
    private final SachTacGiaRepository sachTacGiaRepository;
    private final BanSaoSachRepository banSaoSachRepository;

    @Override
    public List<SachResponse> findAll() {
        return sachRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<SachResponse> search(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return findAll();
        }
        String kw = tuKhoa.trim();
        return sachRepository.findByTenSachContainingIgnoreCaseOrCodeContainingIgnoreCaseOrIsbnContainingIgnoreCase(kw, kw, kw)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public SachResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public SachResponse findByCode(String code) {
        Sach entity = sachRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public SachResponse create(SachRequest request) {
        String code = request.getCode().trim();
        if (sachRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã sách đã tồn tại: " + code);
        }
        if (request.getIsbn() != null && !request.getIsbn().isBlank()
                && sachRepository.existsByIsbn(request.getIsbn().trim())) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Mã ISBN đã tồn tại.");
        }
        Sach entity = new Sach();
        entity.setCode(code);
        applyFields(entity, request);
        Sach saved = sachRepository.save(entity);
        syncTacGias(saved, request.getTacGiaIds());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public SachResponse update(UUID id, SachRequest request) {
        Sach entity = getEntity(id);
        String newCode = request.getCode().trim();
        if (!entity.getCode().equalsIgnoreCase(newCode) && sachRepository.existsByCodeIgnoreCase(newCode)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã sách đã tồn tại: " + newCode);
        }
        String newIsbn = request.getIsbn() != null ? request.getIsbn().trim() : null;
        if (newIsbn != null && !newIsbn.isBlank()
                && !newIsbn.equals(entity.getIsbn())
                && sachRepository.existsByIsbn(newIsbn)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Mã ISBN đã tồn tại.");
        }
        entity.setCode(newCode);
        applyFields(entity, request);
        Sach saved = sachRepository.save(entity);
        if (request.getTacGiaIds() != null) {
            sachTacGiaRepository.deleteBySach_Id(saved.getId());
            syncTacGias(saved, request.getTacGiaIds());
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Sach entity = getEntity(id);
        sachTacGiaRepository.deleteBySach_Id(entity.getId());
        sachRepository.delete(entity);
    }

    private void applyFields(Sach entity, SachRequest request) {
        entity.setTenSach(request.getTenSach().trim());
        entity.setTheLoai(request.getTheLoaiId() != null
                ? theLoaiRepository.findById(request.getTheLoaiId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thể loại: " + request.getTheLoaiId()))
                : null);
        entity.setNhaXuatBan(request.getNhaXuatBanId() != null
                ? nhaXuatBanRepository.findById(request.getNhaXuatBanId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà xuất bản: " + request.getNhaXuatBanId()))
                : null);
        entity.setNamXuatBan(request.getNamXuatBan());
        entity.setIsbn(request.getIsbn() != null && !request.getIsbn().isBlank() ? request.getIsbn().trim() : null);
        entity.setNgonNgu(request.getNgonNgu());
        entity.setSoTrang(request.getSoTrang());
        entity.setGiaBia(request.getGiaBia());
        entity.setMoTa(request.getMoTa());
    }

    private void syncTacGias(Sach sach, List<UUID> tacGiaIds) {
        if (tacGiaIds == null || tacGiaIds.isEmpty()) {
            return;
        }
        for (UUID tacGiaId : tacGiaIds.stream().distinct().toList()) {
            TacGia tacGia = tacGiaRepository.findById(tacGiaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tác giả: " + tacGiaId));
            SachTacGia link = SachTacGia.builder()
                    .id(new SachTacGiaId(sach.getId(), tacGia.getId()))
                    .sach(sach)
                    .tacGia(tacGia)
                    .build();
            sachTacGiaRepository.save(link);
        }
    }

    private Sach getEntity(UUID id) {
        return sachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với ID: " + id));
    }

    private SachResponse toResponse(Sach entity) {
        List<SachTacGia> links = sachTacGiaRepository.findBySach_Id(entity.getId());
        List<UUID> tacGiaIds = links.stream().map(l -> l.getTacGia().getId()).toList();
        List<String> tenTacGias = links.stream().map(l -> l.getTacGia().getTenTacGia()).toList();
        int sanSang = (int) banSaoSachRepository.countBySach_IdAndTinhTrang(entity.getId(), "Sẵn sàng");

        return SachResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenSach(entity.getTenSach())
                .theLoaiId(entity.getTheLoai() != null ? entity.getTheLoai().getId() : null)
                .tenTheLoai(entity.getTheLoai() != null ? entity.getTheLoai().getTenTheLoai() : null)
                .nhaXuatBanId(entity.getNhaXuatBan() != null ? entity.getNhaXuatBan().getId() : null)
                .tenNxb(entity.getNhaXuatBan() != null ? entity.getNhaXuatBan().getTenNxb() : null)
                .namXuatBan(entity.getNamXuatBan())
                .isbn(entity.getIsbn())
                .ngonNgu(entity.getNgonNgu())
                .soTrang(entity.getSoTrang())
                .giaBia(entity.getGiaBia())
                .moTa(entity.getMoTa())
                .tacGiaIds(tacGiaIds)
                .tenTacGias(tenTacGias)
                .soLuongSanSang(sanSang)
                .build();
    }
}
