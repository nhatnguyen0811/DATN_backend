package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "SACH")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sach {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaSach", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenSach", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String tenSach;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TheLoaiId", columnDefinition = "UNIQUEIDENTIFIER")
    private TheLoai theLoai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NhaXuatBanId", columnDefinition = "UNIQUEIDENTIFIER")
    private NhaXuatBan nhaXuatBan;

    @Column(name = "NamXuatBan")
    private Integer namXuatBan;

    @Column(name = "ISBN", length = 30, unique = true)
    private String isbn;

    @Column(name = "NgonNgu", columnDefinition = "NVARCHAR(50)")
    private String ngonNgu;

    @Column(name = "SoTrang")
    private Integer soTrang;

    @Column(name = "GiaBia", precision = 18, scale = 2)
    private BigDecimal giaBia;

    @Column(name = "MoTa", columnDefinition = "NVARCHAR(MAX)")
    private String moTa;

    @OneToMany(mappedBy = "sach", fetch = FetchType.LAZY)
    @Builder.Default
    private List<SachTacGia> sachTacGias = new ArrayList<>();

    @OneToMany(mappedBy = "sach", fetch = FetchType.LAZY)
    @Builder.Default
    private List<BanSaoSach> banSaoSachs = new ArrayList<>();

    @OneToMany(mappedBy = "sach", fetch = FetchType.LAZY)
    @Builder.Default
    private List<DatTruoc> datTruocs = new ArrayList<>();

    @OneToMany(mappedBy = "sach", fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChiTietNhap> chiTietNhaps = new ArrayList<>();

    @OneToMany(mappedBy = "sach", fetch = FetchType.LAZY)
    @Builder.Default
    private List<NhaCungCapSach> nhaCungCapSachs = new ArrayList<>();
}
