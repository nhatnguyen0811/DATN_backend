package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePhieuMuonRequest {
    @Size(max = 50)
    private String code;

    @NotNull(message = "Hạn trả không được để trống")
    private LocalDate hanTra;

    private String trangThai;
}

