package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietMuonResponse {
    private UUID id;
    private String code;
    private UUID phieuMuonId;
    private UUID banSaoSachId;
    private String maBanSao;
    private String maVach;
    private UUID sachId;
    private String tenSach;
    private LocalDate ngayTraThucTe;
    private String trangThaiTra;
}
