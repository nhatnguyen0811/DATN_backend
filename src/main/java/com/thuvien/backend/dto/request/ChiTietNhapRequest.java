package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietNhapRequest {
    /** Nếu để trống, hệ thống tự sinh mã chi tiết nhập duy nhất (CTN-XXXXXXXX) */
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID sách không được để trống")
    private UUID sachId;

    @NotNull(message = "Số lượng không được để trống")
    @Positive(message = "Số lượng phải lớn hơn 0")
    private Integer soLuong;

    @NotNull(message = "Đơn giá không được để trống")
    @DecimalMin(value = "0.0", message = "Đơn giá không được âm")
    private BigDecimal donGia;
}
