package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuPhatRequest {
    /** Nếu để trống, hệ thống tự sinh mã phiếu phạt duy nhất (PP-XXXXXXXX) */
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID chi tiết mượn không được để trống")
    private UUID chiTietMuonId;

    @NotBlank(message = "Lý do phạt không được để trống")
    @Size(max = 255)
    private String lyDo;

    @NotNull(message = "Số tiền phạt không được để trống")
    @DecimalMin(value = "0.0", message = "Số tiền phạt không được âm")
    private BigDecimal soTien;

    private LocalDate ngayLap;
}
