package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.List;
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
    private List<UUID> sachIds;
    private List<String> tenSachs;
}
