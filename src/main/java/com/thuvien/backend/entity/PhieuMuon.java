package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "PHIEU_MUON")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuMuon {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaPhieu", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BanDocId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private BanDoc banDoc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NhanVienId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private NhanVien nhanVien;

    @Column(name = "NgayMuon", nullable = false)
    private LocalDate ngayMuon;

    @Column(name = "HanTra", nullable = false)
    private LocalDate hanTra;

    @Column(name = "TrangThai", nullable = false, columnDefinition = "NVARCHAR(30)")
    @Builder.Default
    private String trangThai = "Đang mượn";

    @OneToMany(mappedBy = "phieuMuon", fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChiTietMuon> chiTietMuons = new ArrayList<>();

    @OneToMany(mappedBy = "phieuMuon", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuTra> phieuTras = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.ngayMuon == null) {
            this.ngayMuon = LocalDate.now();
        }
        if (this.trangThai == null || this.trangThai.isBlank()) {
            this.trangThai = "Đang mượn";
        }
    }
}
