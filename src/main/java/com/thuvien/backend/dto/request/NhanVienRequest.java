package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhanVienRequest {
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Họ tên nhân viên không được để trống")
    @Size(min = 2, max = 150, message = "Họ tên nhân viên phải từ 2 đến 150 ký tự")
    private String hoTen;

    @Past(message = "Ngày sinh phải nhỏ hơn ngày hiện tại")
    private LocalDate ngaySinh;

    @Size(max = 10)
    private String gioiTinh;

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

    @Size(max = 255)
    private String diaChi;

    @Size(max = 100)
    private String chucVu;

    private LocalDate ngayVaoLam;
}
