package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichSuMuonTraResponse {
    private UUID phieuMuonId;
    private String maPhieu;
    private String tenBanDoc;
    private String nhanVienLap;
    private String tenSach;
    private String maBanSao;
    private String maVach;
    private LocalDate ngayMuon;
    private LocalDate hanTra;
    private LocalDate ngayTraThucTe;
    private String trangThaiTra;
}
