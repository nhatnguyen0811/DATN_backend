package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePhieuTraRequest {
    @Size(max = 50)
    private String code;

    private LocalDate ngayTra;

    @Size(max = 255)
    private String ghiChu;
}

