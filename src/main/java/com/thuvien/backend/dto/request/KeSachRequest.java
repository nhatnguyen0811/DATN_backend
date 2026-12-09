package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeSachRequest {
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Tên kệ sách không được để trống")
    @Size(max = 100, message = "Tên kệ sách tối đa 100 ký tự")
    private String tenKe;

    @Size(max = 100, message = "Khu vực tối đa 100 ký tự")
    private String khuVuc;

    @NotNull(message = "Sức chứa không được để trống")
    @Positive(message = "Sức chứa của kệ phải lớn hơn 0")
    private Integer sucChua;

    @Size(max = 255)
    private String moTa;
}

