package com.thuvien.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuNhapResponse {
    private UUID id;
    private String code;
    private UUID nhaCungCapId;
    private String tenNcc;
    private UUID nhanVienId;
    private String tenNhanVien;
    private LocalDate ngayNhap;
    private BigDecimal tongTien;
    private List<ChiTietNhapResponse> chiTietNhaps;
}
