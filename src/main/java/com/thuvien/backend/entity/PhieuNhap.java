package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "PHIEU_NHAP")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuNhap {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaPhieuNhap", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NhaCungCapId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private NhaCungCap nhaCungCap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NhanVienId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private NhanVien nhanVien;

    @Column(name = "NgayNhap", nullable = false)
    private LocalDate ngayNhap;

    @Column(name = "TongTien", nullable = false, precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal tongTien = BigDecimal.ZERO;

    @OneToMany(mappedBy = "phieuNhap", fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChiTietNhap> chiTietNhaps = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.ngayNhap == null) {
            this.ngayNhap = LocalDate.now();
        }
        if (this.tongTien == null) {
            this.tongTien = BigDecimal.ZERO;
        }
    }
}
