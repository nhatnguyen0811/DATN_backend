package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "NHAN_VIEN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhanVien {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaNhanVien", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "HoTen", nullable = false, columnDefinition = "NVARCHAR(150)")
    private String hoTen;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "GioiTinh", columnDefinition = "NVARCHAR(10)")
    private String gioiTinh;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "DiaChi", columnDefinition = "NVARCHAR(255)")
    private String diaChi;

    @Column(name = "ChucVu", columnDefinition = "NVARCHAR(100)")
    private String chucVu;

    @Column(name = "NgayVaoLam")
    private LocalDate ngayVaoLam;

    @OneToOne(mappedBy = "nhanVien", fetch = FetchType.LAZY)
    private TaiKhoan taiKhoan;

    @OneToMany(mappedBy = "nhanVien", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuMuon> phieuMuons = new ArrayList<>();

    @OneToMany(mappedBy = "nhanVien", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuTra> phieuTras = new ArrayList<>();

    @OneToMany(mappedBy = "nhanVien", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuNhap> phieuNhaps = new ArrayList<>();
}
