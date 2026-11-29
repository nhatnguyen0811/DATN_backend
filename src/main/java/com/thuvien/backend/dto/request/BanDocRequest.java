package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanDocRequest {
    @NotBlank(message = "Mã bạn đọc (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Họ tên không được để trống")
    @Size(max = 150)
    private String hoTen;

    private LocalDate ngaySinh;

    @Size(max = 10)
    private String gioiTinh;

    @Size(max = 255)
    private String diaChi;

    @Size(max = 15)
    private String soDienThoai;

    @Email(message = "Email không hợp lệ")
    @Size(max = 100)
    private String email;

    private LocalDate ngayDangKy;
    private LocalDate ngayHetHan;
    private String trangThai;
}
