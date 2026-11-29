package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongKeSachResponse {
    private UUID sachId;
    private String maSach;
    private String tenSach;
    private String tenTheLoai;
    private Integer tongSoBanSao;
    private Integer soLuongSanSang;
    private Integer soLuongDangMuon;
}
