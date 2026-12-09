package com.thuvien.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietNhapResponse {
    private UUID id;
    private String code;
    private UUID sachId;
    private String maSach;
    private String tenSach;
    private Integer soLuong;
    private BigDecimal donGia;
    private String viTri;
}
