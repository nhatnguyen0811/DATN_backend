package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.KeSachRequest;
import com.thuvien.backend.dto.response.KeSachResponse;
import com.thuvien.backend.entity.BanSaoSach;
import com.thuvien.backend.entity.KeSach;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.BanSaoSachRepository;
import com.thuvien.backend.repository.KeSachRepository;
import com.thuvien.backend.service.KeSachService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KeSachServiceImpl implements KeSachService {

    public static final List<String> EXCLUDED_SHELF_STATUSES = List.of("Thanh lý", "Mất");

    private final KeSachRepository keSachRepository;
    private final BanSaoSachRepository banSaoSachRepository;

    @Override
    public List<KeSachResponse> findAll() {
        return keSachRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public KeSachResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public KeSachResponse findByCode(String code) {
        KeSach entity = keSachRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kệ sách với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public KeSachResponse create(KeSachRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        String tenKe = request.getTenKe().trim();
        if (keSachRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã kệ sách đã tồn tại: " + code);
        }
        if (keSachRepository.existsByTenKeIgnoreCase(tenKe)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Tên kệ sách đã tồn tại: " + tenKe);
        }
        KeSach entity = KeSach.builder()
                .code(code)
                .tenKe(tenKe)
                .khuVuc(request.getKhuVuc() != null && !request.getKhuVuc().isBlank() ? request.getKhuVuc().trim() : null)
                .sucChua(request.getSucChua())
                .moTa(request.getMoTa())
                .build();
        return toResponse(keSachRepository.save(entity));
    }

    @Override
    @Transactional
    public KeSachResponse update(UUID id, KeSachRequest request) {
        KeSach entity = getEntity(id);
        String oldTenKe = entity.getTenKe();
        String newTenKe = request.getTenKe().trim();

        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && keSachRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã kệ sách đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        if (!oldTenKe.equalsIgnoreCase(newTenKe) && keSachRepository.existsByTenKeIgnoreCase(newTenKe)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Tên kệ sách đã tồn tại: " + newTenKe);
        }

        long currentOccupied = banSaoSachRepository.countByViTriIgnoreCaseAndTinhTrangNotIn(oldTenKe, EXCLUDED_SHELF_STATUSES);
        if (request.getSucChua() < currentOccupied) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "LIB_SHELF_CAPACITY_EXCEEDED",
                    "Sức chứa mới (" + request.getSucChua() + ") không thể nhỏ hơn số sách đang có trên kệ (" + currentOccupied + " cuốn)."
            );
        }

        entity.setTenKe(newTenKe);
        entity.setKhuVuc(request.getKhuVuc() != null && !request.getKhuVuc().isBlank() ? request.getKhuVuc().trim() : null);
        entity.setSucChua(request.getSucChua());
        entity.setMoTa(request.getMoTa());
        KeSach saved = keSachRepository.save(entity);

        if (!oldTenKe.equals(newTenKe)) {
            List<BanSaoSach> copiesOnShelf = banSaoSachRepository.findByViTriIgnoreCase(oldTenKe);
            if (!copiesOnShelf.isEmpty()) {
                copiesOnShelf.forEach(c -> c.setViTri(newTenKe));
                banSaoSachRepository.saveAll(copiesOnShelf);
            }
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        KeSach entity = getEntity(id);
        long totalCopies = banSaoSachRepository.findByViTriIgnoreCase(entity.getTenKe()).size();
        if (totalCopies > 0) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "LIB_SHELF_IN_USE",
                    "Không thể xóa kệ \"" + entity.getTenKe() + "\" vì đang có " + totalCopies + " bản sao sách gắn với kệ này."
            );
        }
        keSachRepository.delete(entity);
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "KE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (keSachRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private KeSach getEntity(UUID id) {
        return keSachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kệ sách với ID: " + id));
    }

    private KeSachResponse toResponse(KeSach entity) {
        int dangChua = (int) banSaoSachRepository.countByViTriIgnoreCaseAndTinhTrangNotIn(
                entity.getTenKe(), EXCLUDED_SHELF_STATUSES);
        int sucChua = entity.getSucChua() != null ? entity.getSucChua() : 50;
        return KeSachResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenKe(entity.getTenKe())
                .khuVuc(entity.getKhuVuc())
                .sucChua(sucChua)
                .dangChua(dangChua)
                .conTrong(Math.max(0, sucChua - dangChua))
                .moTa(entity.getMoTa())
                .build();
    }
}

