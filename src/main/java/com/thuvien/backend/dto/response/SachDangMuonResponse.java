package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SachDangMuonResponse {
    private UUID phieuMuonId;
    private String maPhieu;
    private UUID banDocId;
    private String maBanDoc;
    private String hoTen;
    private UUID sachId;
    private String maSach;
    private String tenSach;
    private UUID banSaoSachId;
    private String maBanSao;
    private String maVach;
    private LocalDate ngayMuon;
    private LocalDate hanTra;
    private String tinhTrangMuon;
}
