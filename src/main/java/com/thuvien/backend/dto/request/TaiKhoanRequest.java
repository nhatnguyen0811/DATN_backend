package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiKhoanRequest {
    @NotBlank(message = "Mã tài khoản (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(max = 50)
    private String tenDangNhap;

    private String matKhau;

    @NotBlank(message = "Vai trò không được để trống")
    @Size(max = 50)
    private String vaiTro;

    private UUID nhanVienId;
    private Boolean trangThai;
}
