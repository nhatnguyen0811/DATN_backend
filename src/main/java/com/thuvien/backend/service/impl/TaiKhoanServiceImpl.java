package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.request.LoginRequest;
import com.thuvien.backend.dto.request.TaiKhoanRequest;
import com.thuvien.backend.dto.response.LoginResponse;
import com.thuvien.backend.dto.response.TaiKhoanResponse;
import com.thuvien.backend.entity.NhanVien;
import com.thuvien.backend.entity.TaiKhoan;
import com.thuvien.backend.exception.BusinessException;
import com.thuvien.backend.exception.ResourceNotFoundException;
import com.thuvien.backend.repository.NhanVienRepository;
import com.thuvien.backend.repository.TaiKhoanRepository;
import com.thuvien.backend.service.TaiKhoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaiKhoanServiceImpl implements TaiKhoanService {

    private static final String ROLE_QUAN_LY = "Quản lý";
    private static final String ROLE_NHAN_VIEN = "Nhân viên";
    private static final Set<String> VALID_ROLES = Set.of(ROLE_QUAN_LY, ROLE_NHAN_VIEN);

    private final TaiKhoanRepository taiKhoanRepository;
    private final NhanVienRepository nhanVienRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<TaiKhoanResponse> findAll() {
        return taiKhoanRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public TaiKhoanResponse findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Override
    public TaiKhoanResponse findByCode(String code) {
        TaiKhoan entity = taiKhoanRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với mã: " + code));
        return toResponse(entity);
    }

    @Override
    @Transactional
    public TaiKhoanResponse create(TaiKhoanRequest request) {
        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim()
                : generateUniqueCode();
        String username = request.getTenDangNhap().trim();
        String vaiTro = request.getVaiTro().trim();
        validateRole(vaiTro);

        if (taiKhoanRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã tài khoản đã tồn tại: " + code);
        }
        if (taiKhoanRepository.existsByTenDangNhap(username)) {
            throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Tên đăng nhập đã tồn tại.");
        }
        if (request.getMatKhau() == null || request.getMatKhau().isBlank()) {
            throw new BusinessException("Mật khẩu không được để trống khi tạo tài khoản.");
        }

        NhanVien nhanVien = null;
        if (request.getNhanVienId() != null) {
            if (taiKhoanRepository.existsByNhanVien_Id(request.getNhanVienId())) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE", "Nhân viên này đã có tài khoản.");
            }
            nhanVien = nhanVienRepository.findById(request.getNhanVienId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + request.getNhanVienId()));
        }

        TaiKhoan entity = TaiKhoan.builder()
                .code(code)
                .tenDangNhap(username)
                .matKhauHash(passwordEncoder.encode(request.getMatKhau()))
                .vaiTro(vaiTro)
                .nhanVien(nhanVien)
                .trangThai(request.getTrangThai() != null ? request.getTrangThai() : Boolean.TRUE)
                .build();
        return toResponse(taiKhoanRepository.save(entity));
    }

    @Override
    @Transactional
    public TaiKhoanResponse update(UUID id, TaiKhoanRequest request) {
        TaiKhoan entity = getEntity(id);
        String vaiTro = request.getVaiTro().trim();
        validateRole(vaiTro);

        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim();
            if (!entity.getCode().equalsIgnoreCase(newCode) && taiKhoanRepository.existsByCodeIgnoreCase(newCode)) {
                throw new BusinessException(HttpStatus.CONFLICT, "LIB_DUPLICATE_CODE", "Mã tài khoản đã tồn tại: " + newCode);
            }
            entity.setCode(newCode);
        }
        entity.setVaiTro(vaiTro);
        if (request.getMatKhau() != null && !request.getMatKhau().isBlank()) {
            entity.setMatKhauHash(passwordEncoder.encode(request.getMatKhau()));
        }
        if (request.getTrangThai() != null) {
            entity.setTrangThai(request.getTrangThai());
        }
        return toResponse(taiKhoanRepository.save(entity));
    }

    @Override
    @Transactional
    public TaiKhoanResponse updateTrangThai(UUID id, Boolean trangThai) {
        TaiKhoan entity = getEntity(id);
        entity.setTrangThai(trangThai);
        return toResponse(taiKhoanRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        taiKhoanRepository.delete(getEntity(id));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(request.getTenDangNhap().trim())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "LIB_AUTH_FAILED",
                        "Tên đăng nhập hoặc mật khẩu không đúng."));

        if (!Boolean.TRUE.equals(tk.getTrangThai())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "LIB_ACCOUNT_LOCKED", "Tài khoản đã bị khóa.");
        }
        if (!passwordEncoder.matches(request.getMatKhau(), tk.getMatKhauHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "LIB_AUTH_FAILED",
                    "Tên đăng nhập hoặc mật khẩu không đúng.");
        }
        if (request.getVaiTro() != null && !request.getVaiTro().isBlank()) {
            String expectedRole = request.getVaiTro().trim();
            if (!expectedRole.equalsIgnoreCase(tk.getVaiTro())) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "LIB_ROLE_MISMATCH",
                        "Tài khoản này thuộc vai trò \"" + tk.getVaiTro() + "\", không phải \"" + expectedRole + "\".");
            }
        }

        return LoginResponse.builder()
                .id(tk.getId())
                .code(tk.getCode())
                .tenDangNhap(tk.getTenDangNhap())
                .vaiTro(tk.getVaiTro())
                .nhanVienId(tk.getNhanVien() != null ? tk.getNhanVien().getId() : null)
                .tenNhanVien(tk.getNhanVien() != null ? tk.getNhanVien().getHoTen() : null)
                .permissions(resolvePermissions(tk.getVaiTro()))
                .message("Đăng nhập thành công với vai trò " + tk.getVaiTro())
                .build();
    }

    private void validateRole(String vaiTro) {
        if (!VALID_ROLES.contains(vaiTro)) {
            throw new BusinessException("Vai trò chỉ chấp nhận \"Quản lý\" hoặc \"Nhân viên\".");
        }
    }

    private List<String> resolvePermissions(String vaiTro) {
        if (ROLE_QUAN_LY.equalsIgnoreCase(vaiTro)) {
            return List.of(
                    "VIEW_REPORTS",
                    "MANAGE_BOOKS",
                    "MANAGE_CATEGORIES",
                    "MANAGE_READERS",
                    "MANAGE_LOANS",
                    "MANAGE_RESERVATIONS_FINES",
                    "MANAGE_IMPORTS",
                    "MANAGE_STAFF",
                    "MANAGE_ACCOUNTS"
            );
        }
        return List.of(
                "MANAGE_BOOKS",
                "MANAGE_CATEGORIES",
                "MANAGE_READERS",
                "MANAGE_LOANS",
                "MANAGE_RESERVATIONS_FINES",
                "MANAGE_IMPORTS"
        );
    }

    private String generateUniqueCode() {
        String candidate;
        do {
            candidate = "TK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (taiKhoanRepository.existsByCodeIgnoreCase(candidate));
        return candidate;
    }

    private TaiKhoan getEntity(UUID id) {
        return taiKhoanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với ID: " + id));
    }

    private TaiKhoanResponse toResponse(TaiKhoan entity) {
        return TaiKhoanResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .tenDangNhap(entity.getTenDangNhap())
                .vaiTro(entity.getVaiTro())
                .nhanVienId(entity.getNhanVien() != null ? entity.getNhanVien().getId() : null)
                .tenNhanVien(entity.getNhanVien() != null ? entity.getNhanVien().getHoTen() : null)
                .trangThai(entity.getTrangThai())
                .build();
    }
}
