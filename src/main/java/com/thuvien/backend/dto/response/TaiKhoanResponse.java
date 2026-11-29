package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiKhoanResponse {
    private UUID id;
    private String code;
    private String tenDangNhap;
    private String vaiTro;
    private UUID nhanVienId;
    private String tenNhanVien;
    private Boolean trangThai;
}
