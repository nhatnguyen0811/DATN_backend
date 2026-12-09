package com.thuvien.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class XepKePhieuNhapRequest {
    @NotEmpty(message = "Danh sách xếp kệ không được rỗng")
    @Valid
    private List<XepKeItemRequest> danhSachXepKe;
}

