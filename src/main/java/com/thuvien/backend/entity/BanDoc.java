package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "BAN_DOC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanDoc {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaBanDoc", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "HoTen", nullable = false, columnDefinition = "NVARCHAR(150)")
    private String hoTen;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "GioiTinh", columnDefinition = "NVARCHAR(10)")
    private String gioiTinh;

    @Column(name = "DiaChi", columnDefinition = "NVARCHAR(255)")
    private String diaChi;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "NgayDangKy", nullable = false)
    private LocalDate ngayDangKy;

    @Column(name = "NgayHetHan")
    private LocalDate ngayHetHan;

    @Column(name = "TrangThai", nullable = false, columnDefinition = "NVARCHAR(30)")
    @Builder.Default
    private String trangThai = "Hoạt động";

    @OneToMany(mappedBy = "banDoc", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuMuon> phieuMuons = new ArrayList<>();

    @OneToMany(mappedBy = "banDoc", fetch = FetchType.LAZY)
    @Builder.Default
    private List<DatTruoc> datTruocs = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.ngayDangKy == null) {
            this.ngayDangKy = LocalDate.now();
        }
        if (this.trangThai == null || this.trangThai.isBlank()) {
            this.trangThai = "Hoạt động";
        }
    }
}
