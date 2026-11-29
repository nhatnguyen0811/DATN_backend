package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "PHIEU_PHAT")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuPhat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaPhieuPhat", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ChiTietMuonId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private ChiTietMuon chiTietMuon;

    @Column(name = "LyDo", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String lyDo;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal soTien = BigDecimal.ZERO;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap;

    @Column(name = "TrangThai", nullable = false, columnDefinition = "NVARCHAR(30)")
    @Builder.Default
    private String trangThai = "Chưa thanh toán";

    @PrePersist
    protected void onCreate() {
        if (this.soTien == null) {
            this.soTien = BigDecimal.ZERO;
        }
        if (this.ngayLap == null) {
            this.ngayLap = LocalDate.now();
        }
        if (this.trangThai == null || this.trangThai.isBlank()) {
            this.trangThai = "Chưa thanh toán";
        }
    }
}
