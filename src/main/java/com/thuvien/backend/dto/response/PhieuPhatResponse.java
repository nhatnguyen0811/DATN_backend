package com.thuvien.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuPhatResponse {
    private UUID id;
    private String code;
    private UUID chiTietMuonId;
    private String maChiTiet;
    private String lyDo;
    private BigDecimal soTien;
    private LocalDate ngayLap;
    private String trangThai;
}
