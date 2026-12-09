package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.NhaCungCapRequest;
import com.thuvien.backend.dto.response.NhaCungCapResponse;
import com.thuvien.backend.entity.NhaCungCap;
import com.thuvien.backend.entity.NhaCungCapSach;
import com.thuvien.backend.entity.NhaCungCapSachId;
import com.thuvien.backend.entity.Sach;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.NhaCungCapRepository;
import com.thuvien.backend.repository.NhaCungCapSachRepository;
import com.thuvien.backend.repository.SachRepository;
import com.thuvien.backend.service.NhaCungCapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NhaCungCapServiceImpl implements NhaCungCapService {

    private final NhaCungCapRepository nhaCungCapRepository;
    private final SachRepository sachRepository;
    private final NhaCungCapSachRepository nhaCungCapSachRepository;

    @Override
    public List<NhaCungCapResponse> findAll(String keyword) {
        List<NhaCungCap> list = (keyword != null && !keyword.isBlank())
                ? nhaCungCapRepository.findByTenNccContainingIgnoreCase(keyword.trim())
                : nhaCungCapRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public NhaCungCapResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public NhaCungCapResponse findByCode(String code) {
        NhaCungCap entity = nhaCungCapRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public NhaCungCapResponse create(NhaCungCapRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        if (nhaCungCapRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã nhà cung cấp đã tồn tại: " + code);
        }
        NhaCungCap entity = NhaCungCap.builder()
                .code(code)
                .tenNcc(request.getTenNcc().trim())
                .diaChi(request.getDiaChi())
                .soDienThoai(blankToNull(request.getSoDienThoai()))
                .email(blankToNull(request.getEmail()))
                .build();
        NhaCungCap saved = nhaCungCapRepository.save(entity);
        syncSachs(saved, request.getSachIds());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public NhaCungCapResponse update(UUID id, NhaCungCapRequest request) {
        NhaCungCap entity = getEntity(id);
        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && nhaCungCapRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã nhà cung cấp đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        entity.setTenNcc(request.getTenNcc().trim());
        entity.setDiaChi(request.getDiaChi());
        entity.setSoDienThoai(blankToNull(request.getSoDienThoai()));
        entity.setEmail(blankToNull(request.getEmail()));
        NhaCungCap saved = nhaCungCapRepository.save(entity);
        if (request.getSachIds() != null) {
            nhaCungCapSachRepository.deleteByNhaCungCap_Id(saved.getId());
            nhaCungCapSachRepository.flush();
            syncSachs(saved, request.getSachIds());
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        NhaCungCap entity = getEntity(id);
        nhaCungCapSachRepository.deleteByNhaCungCap_Id(entity.getId());
        nhaCungCapRepository.delete(entity);
    }

    private void syncSachs(NhaCungCap ncc, List<UUID> sachIds) {
        if (sachIds == null || sachIds.isEmpty()) {
            return;
        }
        for (UUID sachId : sachIds.stream().distinct().toList()) {
            Sach sach = sachRepository.findById(sachId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đầu sách: " + sachId));
            NhaCungCapSach link = NhaCungCapSach.builder()
                    .id(new NhaCungCapSachId(ncc.getId(), sach.getId()))
                    .nhaCungCap(ncc)
                    .sach(sach)
                    .build();
            nhaCungCapSachRepository.save(link);
        }
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "NCC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (nhaCungCapRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private String blankToNull(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }

    private NhaCungCap getEntity(UUID id) {
        return nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp với ID: " + id));
    }

    private NhaCungCapResponse toResponse(NhaCungCap entity) {
        List<NhaCungCapSach> links = nhaCungCapSachRepository.findByNhaCungCap_Id(entity.getId());
        List<UUID> sachIds = links.stream().map(l -> l.getSach().getId()).toList();
        List<String> tenSachs = links.stream().map(l -> l.getSach().getTenSach()).toList();
        return NhaCungCapResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenNcc(entity.getTenNcc())
                .diaChi(entity.getDiaChi())
                .soDienThoai(entity.getSoDienThoai())
                .email(entity.getEmail())
                .sachIds(sachIds)
                .tenSachs(tenSachs)
                .build();
    }
}
