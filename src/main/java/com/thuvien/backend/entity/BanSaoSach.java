package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "BAN_SAO_SACH")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanSaoSach {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaBanSao", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SachId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private Sach sach;

    @Column(name = "MaVach", length = 50, nullable = false, unique = true)
    private String maVach;

    @Column(name = "ViTri", columnDefinition = "NVARCHAR(100)")
    private String viTri;

    @Column(name = "NgayNhap")
    private LocalDate ngayNhap;

    @Column(name = "TinhTrang", nullable = false, columnDefinition = "NVARCHAR(30)")
    @Builder.Default
    private String tinhTrang = "Sẵn sàng";

    @OneToMany(mappedBy = "banSaoSach", fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChiTietMuon> chiTietMuons = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.ngayNhap == null) {
            this.ngayNhap = LocalDate.now();
        }
        if (this.tinhTrang == null || this.tinhTrang.isBlank()) {
            this.tinhTrang = "Sẵn sàng";
        }
    }
}
