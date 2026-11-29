package com.thuvien.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuNhapRequest {
    /** Nếu để trống, hệ thống tự sinh mã phiếu nhập duy nhất (PN-XXXXXXXX) */
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID nhà cung cấp không được để trống")
    private UUID nhaCungCapId;

    @NotNull(message = "ID nhân viên không được để trống")
    private UUID nhanVienId;

    private LocalDate ngayNhap;

    @NotEmpty(message = "Chi tiết nhập không được để trống")
    @Valid
    private List<ChiTietNhapRequest> chiTietNhaps;
}
