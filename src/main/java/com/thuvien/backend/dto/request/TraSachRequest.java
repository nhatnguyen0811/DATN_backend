package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraSachRequest {
    /** Nếu để trống, hệ thống tự sinh mã phiếu trả duy nhất (PT-XXXXXXXX) */
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID chi tiết mượn không được để trống")
    private UUID chiTietMuonId;

    @NotNull(message = "ID nhân viên không được để trống")
    private UUID nhanVienId;

    /** Mặc định: "Đã trả". Có thể là "Mất" hoặc "Hư hỏng" */
    @Builder.Default
    private String trangThaiTra = "Đã trả";

    @Size(max = 255)
    private String ghiChu;
}
