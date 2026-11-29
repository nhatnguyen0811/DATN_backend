package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCapResponse {
    private UUID id;
    private String code;
    private String tenNcc;
    private String diaChi;
    private String soDienThoai;
    private String email;
}
