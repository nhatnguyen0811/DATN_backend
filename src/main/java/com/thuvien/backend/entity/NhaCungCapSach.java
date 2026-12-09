package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NHA_CUNG_CAP_SACH")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCapSach {

    @EmbeddedId
    private NhaCungCapSachId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("nhaCungCapId")
    @JoinColumn(name = "NhaCungCapId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private NhaCungCap nhaCungCap;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("sachId")
    @JoinColumn(name = "SachId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private Sach sach;
}

