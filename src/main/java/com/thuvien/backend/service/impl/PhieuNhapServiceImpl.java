package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.ChiTietNhapRequest;
import com.thuvien.backend.dto.request.PhieuNhapRequest;
import com.thuvien.backend.dto.response.ChiTietNhapResponse;
import com.thuvien.backend.dto.response.PhieuNhapResponse;
import com.thuvien.backend.entity.*;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.*;
import com.thuvien.backend.service.PhieuNhapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhieuNhapServiceImpl implements PhieuNhapService {

    private final PhieuNhapRepository phieuNhapRepository;
    private final ChiTietNhapRepository chiTietNhapRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final NhanVienRepository nhanVienRepository;
    private final SachRepository sachRepository;

    @Override
    public List<PhieuNhapResponse> findAll(UUID nhaCungCapId) {
        List<PhieuNhap> list = (nhaCungCapId != null)
                ? phieuNhapRepository.findByNhaCungCap_Id(nhaCungCapId)
                : phieuNhapRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public PhieuNhapResponse findById(UUID id) {
        PhieuNhap entity = phieuNhapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với ID: " + id));
        return toResponse(entity);
    }

    @Override
    public PhieuNhapResponse findByCode(String code) {
        PhieuNhap entity = phieuNhapRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public PhieuNhapResponse create(PhieuNhapRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : "PN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        if (phieuNhapRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu nhập đã tồn tại: " + code);
        }
        NhaCungCap ncc = nhaCungCapRepository.findById(request.getNhaCungCapId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp: " + request.getNhaCungCapId()));
        NhanVien nv = nhanVienRepository.findById(request.getNhanVienId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + request.getNhanVienId()));

        BigDecimal tongTien = request.getChiTietNhaps().stream()
                .map(item -> item.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        PhieuNhap phieuNhap = PhieuNhap.builder()
                .code(code)
                .nhaCungCap(ncc)
                .nhanVien(nv)
                .ngayNhap(request.getNgayNhap())
                .tongTien(tongTien)
                .build();
        PhieuNhap saved = phieuNhapRepository.save(phieuNhap);

        for (ChiTietNhapRequest item : request.getChiTietNhaps()) {
            String ctCode = (item.getCode() != null && !item.getCode().isBlank())
                    ? item.getCode().trim()
                    : "CTN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (chiTietNhapRepository.existsByCodeIgnoreCase(ctCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã chi tiết nhập đã tồn tại: " + ctCode);
            }
            Sach sach = sachRepository.findById(item.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách: " + item.getSachId()));
            ChiTietNhap ct = ChiTietNhap.builder()
                    .code(ctCode)
                    .phieuNhap(saved)
                    .sach(sach)
                    .soLuong(item.getSoLuong())
                    .donGia(item.getDonGia())
                    .build();
            chiTietNhapRepository.save(ct);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public PhieuNhapResponse update(UUID id, PhieuNhapRequest request) {
        PhieuNhap entity = phieuNhapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với ID: " + id));
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && phieuNhapRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã phiếu nhập đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        NhaCungCap ncc = nhaCungCapRepository.findById(request.getNhaCungCapId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp: " + request.getNhaCungCapId()));
        NhanVien nv = nhanVienRepository.findById(request.getNhanVienId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + request.getNhanVienId()));

        BigDecimal tongTien = request.getChiTietNhaps().stream()
                .map(item -> item.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        entity.setNhaCungCap(ncc);
        entity.setNhanVien(nv);
        if (request.getNgayNhap() != null) {
            entity.setNgayNhap(request.getNgayNhap());
        }
        entity.setTongTien(tongTien);
        PhieuNhap saved = phieuNhapRepository.save(entity);

        chiTietNhapRepository.deleteByPhieuNhap_Id(saved.getId());
        chiTietNhapRepository.flush();

        for (ChiTietNhapRequest item : request.getChiTietNhaps()) {
            String ctCode = (item.getCode() != null && !item.getCode().isBlank())
                    ? item.getCode().trim()
                    : "CTN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (chiTietNhapRepository.existsByCodeIgnoreCase(ctCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã chi tiết nhập đã tồn tại: " + ctCode);
            }
            Sach sach = sachRepository.findById(item.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách: " + item.getSachId()));
            ChiTietNhap ct = ChiTietNhap.builder()
                    .code(ctCode)
                    .phieuNhap(saved)
                    .sach(sach)
                    .soLuong(item.getSoLuong())
                    .donGia(item.getDonGia())
                    .build();
            chiTietNhapRepository.save(ct);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        PhieuNhap entity = phieuNhapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với ID: " + id));
        chiTietNhapRepository.deleteByPhieuNhap_Id(entity.getId());
        phieuNhapRepository.delete(entity);
    }

    private PhieuNhapResponse toResponse(PhieuNhap entity) {
        List<ChiTietNhapResponse> details = chiTietNhapRepository.findByPhieuNhap_Id(entity.getId())
                .stream()
                .map(ct -> ChiTietNhapResponse.builder()
                        .id(ct.getId())
                        .code(ct.getCode())
                        .sachId(ct.getSach().getId())
                        .maSach(ct.getSach().getCode())
                        .tenSach(ct.getSach().getTenSach())
                        .soLuong(ct.getSoLuong())
                        .donGia(ct.getDonGia())
                        .build())
                .toList();

        return PhieuNhapResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .nhaCungCapId(entity.getNhaCungCap().getId())
                .tenNcc(entity.getNhaCungCap().getTenNcc())
                .nhanVienId(entity.getNhanVien().getId())
                .tenNhanVien(entity.getNhanVien().getHoTen())
                .ngayNhap(entity.getNgayNhap())
                .tongTien(entity.getTongTien())
                .chiTietNhaps(details)
                .build();
    }
}
