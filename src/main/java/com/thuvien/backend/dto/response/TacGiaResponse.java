package com.thuvien.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TacGiaResponse {
    private UUID id;
    private String code;
    private String tenTacGia;
    private LocalDate ngaySinh;
    private String quocTich;
    private String tieuSu;
}
