package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCapRequest {
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    @Size(max = 150)
    private String tenNcc;

    @Size(max = 255)
    private String diaChi;

    @Pattern(
            regexp = "^$|^0[0-9]{9}$",
            message = "Số điện thoại phải gồm đúng 10 chữ số và bắt đầu bằng số 0"
    )
    private String soDienThoai;

    @Pattern(
            regexp = "^$|^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email không đúng định dạng (ví dụ: ten@gmail.com)"
    )
    @Size(max = 100)
    private String email;

    private List<UUID> sachIds;
}
