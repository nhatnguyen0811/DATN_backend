package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.ChiTietNhapRequest;
import com.thuvien.backend.dto.request.PhieuNhapRequest;
import com.thuvien.backend.dto.request.XepKeItemRequest;
import com.thuvien.backend.dto.request.XepKePhieuNhapRequest;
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
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhieuNhapServiceImpl implements PhieuNhapService {

    private static final String DEFAULT_SHELF = "Chờ xếp kệ";

    private final PhieuNhapRepository phieuNhapRepository;
    private final ChiTietNhapRepository chiTietNhapRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final NhaCungCapSachRepository nhaCungCapSachRepository;
    private final NhanVienRepository nhanVienRepository;
    private final SachRepository sachRepository;
    private final BanSaoSachRepository banSaoSachRepository;
    private final ChiTietMuonRepository chiTietMuonRepository;
    private final KeSachRepository keSachRepository;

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

        AtomicInteger copySeq = new AtomicInteger(1);
        for (ChiTietNhapRequest item : request.getChiTietNhaps()) {
            String ctCode = (item.getCode() != null && !item.getCode().isBlank())
                    ? item.getCode().trim()
                    : "CTN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (chiTietNhapRepository.existsByCodeIgnoreCase(ctCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã chi tiết nhập đã tồn tại: " + ctCode);
            }
            Sach sach = sachRepository.findById(item.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách: " + item.getSachId()));
            validateBookBelongsToSupplier(ncc, sach);
            ChiTietNhap ct = ChiTietNhap.builder()
                    .code(ctCode)
                    .phieuNhap(saved)
                    .sach(sach)
                    .soLuong(item.getSoLuong())
                    .donGia(item.getDonGia())
                    .build();
            chiTietNhapRepository.save(ct);
            createCopiesForImport(saved, sach, item.getSoLuong(), copySeq);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public PhieuNhapResponse update(UUID id, PhieuNhapRequest request) {
        PhieuNhap entity = phieuNhapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với ID: " + id));
        String oldCode = entity.getCode();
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

        removeAutoCreatedCopies(oldCode);

        entity.setNhaCungCap(ncc);
        entity.setNhanVien(nv);
        if (request.getNgayNhap() != null) {
            entity.setNgayNhap(request.getNgayNhap());
        }
        entity.setTongTien(tongTien);
        PhieuNhap saved = phieuNhapRepository.save(entity);

        chiTietNhapRepository.deleteByPhieuNhap_Id(saved.getId());
        chiTietNhapRepository.flush();

        AtomicInteger copySeq = new AtomicInteger(1);
        for (ChiTietNhapRequest item : request.getChiTietNhaps()) {
            String ctCode = (item.getCode() != null && !item.getCode().isBlank())
                    ? item.getCode().trim()
                    : "CTN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (chiTietNhapRepository.existsByCodeIgnoreCase(ctCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã chi tiết nhập đã tồn tại: " + ctCode);
            }
            Sach sach = sachRepository.findById(item.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách: " + item.getSachId()));
            validateBookBelongsToSupplier(ncc, sach);
            ChiTietNhap ct = ChiTietNhap.builder()
                    .code(ctCode)
                    .phieuNhap(saved)
                    .sach(sach)
                    .soLuong(item.getSoLuong())
                    .donGia(item.getDonGia())
                    .build();
            chiTietNhapRepository.save(ct);
            createCopiesForImport(saved, sach, item.getSoLuong(), copySeq);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public PhieuNhapResponse xepKe(UUID id, XepKePhieuNhapRequest request) {
        PhieuNhap entity = phieuNhapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với ID: " + id));
        List<BanSaoSach> copies = findCopiesOfImport(entity.getCode());
        if (copies.isEmpty()) {
            throw new BusinessException("Phiếu nhập " + entity.getCode() + " không có bản sao nào để xếp kệ.");
        }

        Map<UUID, KeSach> shelfBySachId = new HashMap<>();
        for (XepKeItemRequest item : request.getDanhSachXepKe()) {
            String requestedName = item.getViTri().trim();
            KeSach ke = keSachRepository.findByTenKeIgnoreCase(requestedName)
                    .orElseThrow(() -> new BusinessException(
                            HttpStatus.BAD_REQUEST,
                            "LIB_INVALID_SHELF",
                            "Vị trí kệ \"" + requestedName + "\" không tồn tại trong danh mục Kệ sách. Vui lòng chọn kệ hợp lệ."
                    ));
            shelfBySachId.put(item.getSachId(), ke);
        }

        Map<UUID, KeSach> targetShelfById = new LinkedHashMap<>();
        Map<UUID, Long> addingCountByShelfId = new HashMap<>();
        List<BanSaoSach> matchedCopies = new ArrayList<>();

        for (BanSaoSach copy : copies) {
            KeSach targetKe = shelfBySachId.get(copy.getSach().getId());
            if (targetKe == null) {
                continue;
            }
            matchedCopies.add(copy);
            boolean countsForCapacity = !KeSachServiceImpl.EXCLUDED_SHELF_STATUSES.contains(copy.getTinhTrang());
            boolean alreadyOnTarget = copy.getViTri() != null && copy.getViTri().equalsIgnoreCase(targetKe.getTenKe());
            if (countsForCapacity && !alreadyOnTarget) {
                targetShelfById.put(targetKe.getId(), targetKe);
                addingCountByShelfId.merge(targetKe.getId(), 1L, Long::sum);
            }
        }

        if (matchedCopies.isEmpty()) {
            throw new BusinessException("Không tìm thấy bản sao phù hợp trong phiếu nhập để cập nhật vị trí kệ.");
        }

        for (Map.Entry<UUID, Long> entry : addingCountByShelfId.entrySet()) {
            KeSach ke = targetShelfById.get(entry.getKey());
            long adding = entry.getValue();
            long currentOccupied = banSaoSachRepository.countByViTriIgnoreCaseAndTinhTrangNotIn(
                    ke.getTenKe(), KeSachServiceImpl.EXCLUDED_SHELF_STATUSES);
            if (currentOccupied + adding > ke.getSucChua()) {
                long remaining = Math.max(0, ke.getSucChua() - currentOccupied);
                throw new BusinessException(
                        HttpStatus.BAD_REQUEST,
                        "LIB_SHELF_CAPACITY_EXCEEDED",
                        "Kệ \"" + ke.getTenKe() + "\" chỉ còn trống " + remaining + "/" + ke.getSucChua()
                                + " chỗ, không đủ để xếp thêm " + adding + " cuốn."
                );
            }
        }

        for (BanSaoSach copy : matchedCopies) {
            KeSach targetKe = shelfBySachId.get(copy.getSach().getId());
            copy.setViTri(targetKe.getTenKe());
        }
        banSaoSachRepository.saveAll(matchedCopies);
        banSaoSachRepository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        PhieuNhap entity = phieuNhapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập với ID: " + id));
        removeAutoCreatedCopies(entity.getCode());
        chiTietNhapRepository.deleteByPhieuNhap_Id(entity.getId());
        phieuNhapRepository.delete(entity);
    }

    private void createCopiesForImport(PhieuNhap phieuNhap, Sach sach, int soLuong, AtomicInteger copySeq) {
        String prefix = buildCopyCodePrefix(phieuNhap.getCode());
        LocalDate ngayNhap = phieuNhap.getNgayNhap() != null ? phieuNhap.getNgayNhap() : LocalDate.now();
        for (int i = 0; i < soLuong; i++) {
            String bsCode = generateUniqueBanSaoCode(prefix, copySeq);
            String maVach = generateUniqueMaVach(bsCode);
            BanSaoSach banSao = BanSaoSach.builder()
                    .code(bsCode)
                    .sach(sach)
                    .maVach(maVach)
                    .viTri(DEFAULT_SHELF)
                    .ngayNhap(ngayNhap)
                    .tinhTrang("Sẵn sàng")
                    .build();
            banSaoSachRepository.save(banSao);
        }
    }

    private List<BanSaoSach> findCopiesOfImport(String phieuNhapCode) {
        List<BanSaoSach> byPrefix = banSaoSachRepository.findByCodeStartingWithIgnoreCase(buildCopyCodePrefix(phieuNhapCode));
        if (!byPrefix.isEmpty()) {
            return byPrefix;
        }
        return banSaoSachRepository.findByViTri("Kho nhập (" + phieuNhapCode + ")");
    }

    private void removeAutoCreatedCopies(String phieuNhapCode) {
        List<BanSaoSach> copies = findCopiesOfImport(phieuNhapCode);
        if (copies.isEmpty()) {
            return;
        }
        for (BanSaoSach copy : copies) {
            if (chiTietMuonRepository.existsByBanSaoSach_Id(copy.getId())
                    || !"Sẵn sàng".equals(copy.getTinhTrang())) {
                throw new BusinessException(
                        HttpStatus.CONFLICT,
                        "LIB_IMPORT_IN_USE",
                        "Không thể xóa hoặc sửa phiếu nhập " + phieuNhapCode
                                + " vì đã có bản sao sách từ phiếu nhập này được mượn hoặc thay đổi trạng thái."
                );
            }
        }
        banSaoSachRepository.deleteAll(copies);
        banSaoSachRepository.flush();
    }

    private String buildCopyCodePrefix(String phieuNhapCode) {
        String tag = phieuNhapCode.trim().toUpperCase();
        if (tag.startsWith("PN-")) {
            tag = tag.substring(3);
        }
        tag = tag.replaceAll("[^A-Z0-9]", "");
        if (tag.length() > 12) {
            tag = tag.substring(0, 12);
        }
        return "BS-" + tag + "-";
    }

    private String generateUniqueBanSaoCode(String prefix, AtomicInteger copySeq) {
        String candidate;
        do {
            candidate = prefix + String.format("%03d", copySeq.getAndIncrement());
        } while (banSaoSachRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private String generateUniqueMaVach(String bsCode) {
        String candidate = "BC-" + bsCode;
        while (banSaoSachRepository.existsByMaVach(candidate)) {
            candidate = "BC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        return candidate;
    }

    private void validateBookBelongsToSupplier(NhaCungCap ncc, Sach sach) {
        if (!nhaCungCapSachRepository.existsByNhaCungCap_IdAndSach_Id(ncc.getId(), sach.getId())) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "LIB_INVALID_SUPPLIER_BOOK",
                    "Đầu sách \"" + sach.getTenSach() + "\" không thuộc danh mục cung cấp của nhà cung cấp \"" + ncc.getTenNcc() + "\"."
            );
        }
    }

    private PhieuNhapResponse toResponse(PhieuNhap entity) {
        List<BanSaoSach> copies = findCopiesOfImport(entity.getCode());
        Map<UUID, String> shelfBySach = copies.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getSach().getId(),
                        Collectors.mapping(
                                c -> c.getViTri() != null ? c.getViTri() : DEFAULT_SHELF,
                                Collectors.collectingAndThen(
                                        Collectors.toCollection(LinkedHashSet::new),
                                        set -> String.join(", ", set)
                                )
                        )
                ));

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
                        .viTri(shelfBySach.getOrDefault(ct.getSach().getId(), DEFAULT_SHELF))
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
