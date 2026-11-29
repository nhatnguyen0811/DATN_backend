package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SachRequest {
    @NotBlank(message = "Mã sách (code) không được để trống")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên sách không được để trống")
    @Size(max = 255)
    private String tenSach;

    private UUID theLoaiId;
    private UUID nhaXuatBanId;

    @Min(value = 1, message = "Năm xuất bản phải từ 1 đến 2100")
    @Max(value = 2100, message = "Năm xuất bản phải từ 1 đến 2100")
    private Integer namXuatBan;

    @Size(max = 30)
    private String isbn;

    @Size(max = 50)
    private String ngonNgu;

    @Positive(message = "Số trang phải lớn hơn 0")
    private Integer soTrang;

    @DecimalMin(value = "0.0", message = "Giá bìa không được âm")
    private BigDecimal giaBia;

    private String moTa;
    private List<UUID> tacGiaIds;
}
