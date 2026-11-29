package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheLoaiRequest {
    @NotBlank(message = "Mã thể loại (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên thể loại không được để trống")
    @Size(max = 100)
    private String tenTheLoai;

    @Size(max = 255)
    private String moTa;
}
