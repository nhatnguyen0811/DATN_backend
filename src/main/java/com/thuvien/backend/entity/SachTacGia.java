package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SACH_TAC_GIA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SachTacGia {

    @EmbeddedId
    private SachTacGiaId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("sachId")
    @JoinColumn(name = "SachId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private Sach sach;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tacGiaId")
    @JoinColumn(name = "TacGiaId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private TacGia tacGia;
}
