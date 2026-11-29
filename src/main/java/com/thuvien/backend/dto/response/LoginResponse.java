package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private UUID id;
    private String code;
    private String tenDangNhap;
    private String vaiTro;
    private UUID nhanVienId;
    private String tenNhanVien;
    private List<String> permissions;
    private String message;
}
