package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanSaoSachRequest {
    @NotBlank(message = "Mã bản sao (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID sách không được để trống")
    private UUID sachId;

    @NotBlank(message = "Mã vạch không được để trống")
    @Size(max = 50)
    private String maVach;

    @Size(max = 100)
    private String viTri;

    private LocalDate ngayNhap;
    private String tinhTrang;
}
