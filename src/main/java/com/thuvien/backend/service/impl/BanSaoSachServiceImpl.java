package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.BanSaoSachRequest;
import com.thuvien.backend.dto.response.BanSaoSachResponse;
import com.thuvien.backend.entity.BanSaoSach;
import com.thuvien.backend.entity.KeSach;
import com.thuvien.backend.entity.Sach;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.BanSaoSachRepository;
import com.thuvien.backend.repository.KeSachRepository;
import com.thuvien.backend.repository.SachRepository;
import com.thuvien.backend.service.BanSaoSachService;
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
public class BanSaoSachServiceImpl implements BanSaoSachService {

    private static final Set<String> VALID_TINH_TRANG = Set.of("Sẵn sàng", "Đang mượn", "Hư hỏng", "Mất", "Thanh lý");

    private final BanSaoSachRepository banSaoSachRepository;
    private final SachRepository sachRepository;
    private final KeSachRepository keSachRepository;

    @Override
    public List<BanSaoSachResponse> findAll(UUID sachId, String tinhTrang) {
        List<BanSaoSach> list;
        if (sachId != null) {
            list = banSaoSachRepository.findBySach_Id(sachId);
        } else if (tinhTrang != null && !tinhTrang.isBlank()) {
            list = banSaoSachRepository.findByTinhTrang(tinhTrang.trim());
        } else {
            list = banSaoSachRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public BanSaoSachResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public BanSaoSachResponse findByCode(String code) {
        BanSaoSach entity = banSaoSachRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản sao với mã: " + code));
        return toResponse(entity);
    }

    @Override
    public BanSaoSachResponse findByMaVach(String maVach) {
        BanSaoSach entity = banSaoSachRepository.findByMaVach(maVach.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản sao có mã vạch: " + maVach));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public BanSaoSachResponse create(BanSaoSachRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        String maVach = (request.getMaVach() != null && !request.getMaVach().isBlank())
                ? request.getMaVach().trim()
                : generateUniqueMaVach(code);
        if (banSaoSachRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã bản sao đã tồn tại: " + code);
        }
        if (banSaoSachRepository.existsByMaVach(maVach)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Mã vạch bản sao đã tồn tại.");
        }
        Sach sach = sachRepository.findById(request.getSachId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với ID: " + request.getSachId()));

        String tinhTrang = (request.getTinhTrang() != null && !request.getTinhTrang().isBlank())
                ? request.getTinhTrang().trim() : "Sẵn sàng";
        validateTinhTrang(tinhTrang);

        String resolvedViTri = validateAndResolveShelf(request.getViTri(), null, null, tinhTrang);

        BanSaoSach entity = BanSaoSach.builder()
                .code(code)
                .sach(sach)
                .maVach(maVach)
                .viTri(resolvedViTri)
                .ngayNhap(request.getNgayNhap())
                .tinhTrang(tinhTrang)
                .build();
        return toResponse(banSaoSachRepository.save(entity));
    }

    @Override
    @Transactional
    public BanSaoSachResponse update(UUID id, BanSaoSachRequest request) {
        BanSaoSach entity = getEntity(id);
        String oldViTri = entity.getViTri();
        String oldTinhTrang = entity.getTinhTrang();
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && banSaoSachRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã bản sao đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        if (request.getMaVach() != null && !request.getMaVach().isBlank()) {
            String newMaVach = request.getMaVach().trim();
            if (!entity.getMaVach().equals(newMaVach) && banSaoSachRepository.existsByMaVach(newMaVach)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Mã vạch bản sao đã tồn tại.");
            }
            entity.setMaVach(newMaVach);
        }
        if (request.getSachId() != null && !request.getSachId().equals(entity.getSach().getId())) {
            Sach sach = sachRepository.findById(request.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với ID: " + request.getSachId()));
            entity.setSach(sach);
        }
        String newTinhTrang = oldTinhTrang;
        if (request.getTinhTrang() != null && !request.getTinhTrang().isBlank()) {
            newTinhTrang = request.getTinhTrang().trim();
            validateTinhTrang(newTinhTrang);
            entity.setTinhTrang(newTinhTrang);
        }
        entity.setViTri(validateAndResolveShelf(request.getViTri(), oldViTri, oldTinhTrang, newTinhTrang));
        if (request.getNgayNhap() != null) {
            entity.setNgayNhap(request.getNgayNhap());
        }
        return toResponse(banSaoSachRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        banSaoSachRepository.delete(getEntity(id));
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "BS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (banSaoSachRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private String generateUniqueMaVach(String code) {
        String candidate = "BC-" + code;
        while (banSaoSachRepository.existsByMaVach(candidate)) {
            candidate = "BC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        return candidate;
    }

    private String validateAndResolveShelf(String requestedViTri, String oldViTri, String oldTinhTrang, String newTinhTrang) {
        if (requestedViTri == null || requestedViTri.isBlank()) {
            return null;
        }
        String trimmed = requestedViTri.trim();
        if ("Chờ xếp kệ".equalsIgnoreCase(trimmed)) {
            return "Chờ xếp kệ";
        }
        KeSach ke = keSachRepository.findByTenKeIgnoreCase(trimmed)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.BAD_REQUEST,
                        "LIB_INVALID_SHELF",
                        "Vị trí kệ \"" + trimmed + "\" không tồn tại trong danh mục Kệ sách. Vui lòng chọn kệ hợp lệ."
                ));

        boolean willOccupy = !KeSachServiceImpl.EXCLUDED_SHELF_STATUSES.contains(newTinhTrang);
        boolean wasOccupyingSame = oldViTri != null
                && oldViTri.equalsIgnoreCase(ke.getTenKe())
                && oldTinhTrang != null
                && !KeSachServiceImpl.EXCLUDED_SHELF_STATUSES.contains(oldTinhTrang);

        if (willOccupy && !wasOccupyingSame) {
            long currentOccupied = banSaoSachRepository.countByViTriIgnoreCaseAndTinhTrangNotIn(
                    ke.getTenKe(), KeSachServiceImpl.EXCLUDED_SHELF_STATUSES);
            if (currentOccupied + 1 > ke.getSucChua()) {
                throw new BusinessException(
                        HttpStatus.BAD_REQUEST,
                        "LIB_SHELF_CAPACITY_EXCEEDED",
                        "Kệ \"" + ke.getTenKe() + "\" đã đầy (" + currentOccupied + "/" + ke.getSucChua() + " cuốn), vui lòng chọn kệ khác."
                );
            }
        }
        return ke.getTenKe();
    }

    private void validateTinhTrang(String tinhTrang) {
        if (!VALID_TINH_TRANG.contains(tinhTrang)) {
            throw new BusinessException("Tình trạng bản sao không hợp lệ: " + tinhTrang);
        }
    }

    private BanSaoSach getEntity(UUID id) {
        return banSaoSachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản sao sách với ID: " + id));
    }

    private BanSaoSachResponse toResponse(BanSaoSach entity) {
        return BanSaoSachResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .sachId(entity.getSach().getId())
                .maSach(entity.getSach().getCode())
                .tenSach(entity.getSach().getTenSach())
                .maVach(entity.getMaVach())
                .viTri(entity.getViTri())
                .ngayNhap(entity.getNgayNhap())
                .tinhTrang(entity.getTinhTrang())
                .build();
    }
}
