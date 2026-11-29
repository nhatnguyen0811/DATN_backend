package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "CHI_TIET_MUON", uniqueConstraints = @UniqueConstraint(name = "UQ_CTMUON_PHIEU_BANSAO", columnNames = {
        "PhieuMuonId", "BanSaoSachId" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietMuon {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaChiTiet", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PhieuMuonId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private PhieuMuon phieuMuon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BanSaoSachId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private BanSaoSach banSaoSach;

    @Column(name = "NgayTraThucTe")
    private LocalDate ngayTraThucTe;

    @Column(name = "TrangThaiTra", nullable = false, columnDefinition = "NVARCHAR(30)")
    @Builder.Default
    private String trangThaiTra = "Chưa trả";

    @OneToMany(mappedBy = "chiTietMuon", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuPhat> phieuPhats = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.trangThaiTra == null || this.trangThaiTra.isBlank()) {
            this.trangThaiTra = "Chưa trả";
        }
    }
}
