package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.BanSaoSachRequest;
import com.thuvien.backend.dto.response.BanSaoSachResponse;
import com.thuvien.backend.entity.BanSaoSach;
import com.thuvien.backend.entity.Sach;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.BanSaoSachRepository;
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
        String code = request.getCode().trim();
        String maVach = request.getMaVach().trim();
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

        BanSaoSach entity = BanSaoSach.builder()
                .code(code)
                .sach(sach)
                .maVach(maVach)
                .viTri(request.getViTri())
                .ngayNhap(request.getNgayNhap())
                .tinhTrang(tinhTrang)
                .build();
        return toResponse(banSaoSachRepository.save(entity));
    }

    @Override
    @Transactional
    public BanSaoSachResponse update(UUID id, BanSaoSachRequest request) {
        BanSaoSach entity = getEntity(id);
        String newCode = request.getCode().trim();
        String newMaVach = request.getMaVach().trim();
        if (!entity.getCode().equalsIgnoreCase(newCode) && banSaoSachRepository.existsByCodeIgnoreCase(newCode)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã bản sao đã tồn tại: " + newCode);
        }
        if (!entity.getMaVach().equals(newMaVach) && banSaoSachRepository.existsByMaVach(newMaVach)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Mã vạch bản sao đã tồn tại.");
        }
        if (request.getSachId() != null && !request.getSachId().equals(entity.getSach().getId())) {
            Sach sach = sachRepository.findById(request.getSachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với ID: " + request.getSachId()));
            entity.setSach(sach);
        }
        entity.setCode(newCode);
        entity.setMaVach(newMaVach);
        entity.setViTri(request.getViTri());
        if (request.getNgayNhap() != null) {
            entity.setNgayNhap(request.getNgayNhap());
        }
        if (request.getTinhTrang() != null && !request.getTinhTrang().isBlank()) {
            validateTinhTrang(request.getTinhTrang().trim());
            entity.setTinhTrang(request.getTinhTrang().trim());
        }
        return toResponse(banSaoSachRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        banSaoSachRepository.delete(getEntity(id));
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
