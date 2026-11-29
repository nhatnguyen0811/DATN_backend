package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "PHIEU_TRA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuTra {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaPhieuTra", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PhieuMuonId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private PhieuMuon phieuMuon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NhanVienId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private NhanVien nhanVien;

    @Column(name = "NgayTra", nullable = false)
    private LocalDate ngayTra;

    @Column(name = "GhiChu", columnDefinition = "NVARCHAR(255)")
    private String ghiChu;

    @PrePersist
    protected void onCreate() {
        if (this.ngayTra == null) {
            this.ngayTra = LocalDate.now();
        }
    }
}
