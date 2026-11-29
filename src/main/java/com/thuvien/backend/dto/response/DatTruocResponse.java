package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatTruocResponse {
    private UUID id;
    private String code;
    private UUID banDocId;
    private String maBanDoc;
    private String tenBanDoc;
    private UUID sachId;
    private String maSach;
    private String tenSach;
    private LocalDate ngayDat;
    private LocalDate hanNhan;
    private String trangThai;
}
