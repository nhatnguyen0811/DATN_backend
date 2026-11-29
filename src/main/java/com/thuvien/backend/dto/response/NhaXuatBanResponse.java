package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaXuatBanResponse {
    private UUID id;
    private String code;
    private String tenNxb;
    private String diaChi;
    private String soDienThoai;
    private String email;
}
