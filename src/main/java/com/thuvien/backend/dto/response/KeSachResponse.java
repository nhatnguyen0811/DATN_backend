package com.thuvien.backend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeSachResponse {
    private UUID id;
    private String code;
    private String tenKe;
    private String khuVuc;
    private Integer sucChua;
    private Integer dangChua;
    private Integer conTrong;
    private String moTa;
}

