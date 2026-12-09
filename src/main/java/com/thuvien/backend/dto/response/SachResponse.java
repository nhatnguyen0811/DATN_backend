package com.thuvien.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SachResponse {
    private UUID id;
    private String code;
    private String tenSach;
    private UUID theLoaiId;
    private String tenTheLoai;
    private UUID nhaXuatBanId;
    private String tenNxb;
    private Integer namXuatBan;
    private String isbn;
    private String ngonNgu;
    private Integer soTrang;
    private BigDecimal giaBia;
    private String moTa;
    private List<UUID> tacGiaIds;
    private List<String> tenTacGias;
    private List<UUID> nhaCungCapIds;
    private List<String> tenNhaCungCaps;
    private Integer soLuongSanSang;
}
