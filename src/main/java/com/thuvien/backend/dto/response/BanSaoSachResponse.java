package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanSaoSachResponse {
    private UUID id;
    private String code;
    private UUID sachId;
    private String maSach;
    private String tenSach;
    private String maVach;
    private String viTri;
    private LocalDate ngayNhap;
    private String tinhTrang;
}
