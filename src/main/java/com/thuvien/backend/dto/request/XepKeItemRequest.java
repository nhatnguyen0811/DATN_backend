package com.thuvien.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class XepKeItemRequest {
    @NotNull(message = "ID đầu sách không được để trống")
    private UUID sachId;

    @NotBlank(message = "Vị trí kệ không được để trống")
    @Size(max = 100, message = "Vị trí kệ tối đa 100 ký tự")
    private String viTri;
}

