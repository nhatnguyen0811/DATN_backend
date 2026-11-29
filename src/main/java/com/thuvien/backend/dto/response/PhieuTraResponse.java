package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuTraResponse {
    private UUID id;
    private String code;
    private UUID phieuMuonId;
    private String maPhieu;
    private UUID nhanVienId;
    private String tenNhanVien;
    private LocalDate ngayTra;
    private String ghiChu;
}
