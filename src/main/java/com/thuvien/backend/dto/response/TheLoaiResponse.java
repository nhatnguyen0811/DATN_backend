package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheLoaiResponse {
    private UUID id;
    private String code;
    private String tenTheLoai;
    private String moTa;
}
