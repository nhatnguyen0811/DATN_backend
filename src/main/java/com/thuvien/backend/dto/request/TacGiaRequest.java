package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TacGiaRequest {
    @NotBlank(message = "Mã tác giả (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên tác giả không được để trống")
    @Size(max = 150)
    private String tenTacGia;

    private LocalDate ngaySinh;

    @Size(max = 100)
    private String quocTich;

    private String tieuSu;
}
