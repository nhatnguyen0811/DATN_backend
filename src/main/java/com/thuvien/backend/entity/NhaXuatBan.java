package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "NHA_XUAT_BAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaXuatBan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaNXB", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenNXB", nullable = false, columnDefinition = "NVARCHAR(150)")
    private String tenNxb;

    @Column(name = "DiaChi", columnDefinition = "NVARCHAR(255)")
    private String diaChi;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "Email", length = 100)
    private String email;

    @OneToMany(mappedBy = "nhaXuatBan", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Sach> danhSachSach = new ArrayList<>();
}
