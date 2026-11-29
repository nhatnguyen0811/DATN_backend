package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCapRequest {
    @NotBlank(message = "Mã nhà cung cấp (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    @Size(max = 150)
    private String tenNcc;

    @Size(max = 255)
    private String diaChi;

    @Size(max = 15)
    private String soDienThoai;

    @Email(message = "Email không hợp lệ")
    @Size(max = 100)
    private String email;
}
