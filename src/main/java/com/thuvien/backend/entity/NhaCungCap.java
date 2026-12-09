package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "NHA_CUNG_CAP")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCap {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaNCC", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenNCC", nullable = false, columnDefinition = "NVARCHAR(150)")
    private String tenNcc;

    @Column(name = "DiaChi", columnDefinition = "NVARCHAR(255)")
    private String diaChi;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "Email", length = 100)
    private String email;

    @OneToMany(mappedBy = "nhaCungCap", fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhieuNhap> phieuNhaps = new ArrayList<>();

    @OneToMany(mappedBy = "nhaCungCap", fetch = FetchType.LAZY)
    @Builder.Default
    private List<NhaCungCapSach> nhaCungCapSachs = new ArrayList<>();
}
