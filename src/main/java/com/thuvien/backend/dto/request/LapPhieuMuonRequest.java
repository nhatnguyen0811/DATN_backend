package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LapPhieuMuonRequest {
    /** Nếu để trống, hệ thống tự sinh mã phiếu mượn duy nhất (PM-XXXXXXXX) */
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID bạn đọc không được để trống")
    private UUID banDocId;

    @NotNull(message = "ID nhân viên không được để trống")
    private UUID nhanVienId;

    @Positive(message = "Số ngày mượn phải lớn hơn 0")
    @Builder.Default
    private Integer soNgayMuon = 14;

    @NotEmpty(message = "Danh sách ID bản sao không được để trống")
    private List<UUID> danhSachBanSaoId;
}
