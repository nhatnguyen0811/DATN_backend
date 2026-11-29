package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuMuonResponse {
    private UUID id;
    private String code;
    private UUID banDocId;
    private String maBanDoc;
    private String tenBanDoc;
    private UUID nhanVienId;
    private String tenNhanVien;
    private LocalDate ngayMuon;
    private LocalDate hanTra;
    private String trangThai;
    private List<ChiTietMuonResponse> chiTietMuons;
}
