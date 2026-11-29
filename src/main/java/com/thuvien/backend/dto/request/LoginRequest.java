package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {
    @NotBlank(message = "Tên đăng nhập không được để trống")
    private String tenDangNhap;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String matKhau;

    /** Tùy chọn: "Quản lý" hoặc "Nhân viên". Nếu gửi lên, hệ thống đối chiếu đúng vai trò tài khoản. */
    private String vaiTro;
}
