package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatTruocRequest {
    /** Nếu để trống, hệ thống tự sinh mã đặt trước duy nhất (DT-XXXXXXXX) */
    @Size(max = 50)
    private String code;

    @NotNull(message = "ID bạn đọc không được để trống")
    private UUID banDocId;

    @NotNull(message = "ID sách không được để trống")
    private UUID sachId;

    private LocalDate ngayDat;
    private LocalDate hanNhan;
    private String trangThai;
}
