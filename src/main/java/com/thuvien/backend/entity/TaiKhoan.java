package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "TAI_KHOAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiKhoan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaTaiKhoan", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenDangNhap", length = 50, nullable = false, unique = true)
    private String tenDangNhap;

    @Column(name = "MatKhauHash", length = 255, nullable = false)
    private String matKhauHash;

    @Column(name = "VaiTro", nullable = false, columnDefinition = "NVARCHAR(50)")
    private String vaiTro;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NhanVienId", unique = true, columnDefinition = "UNIQUEIDENTIFIER")
    private NhanVien nhanVien;

    @Column(name = "TrangThai", nullable = false)
    @Builder.Default
    private Boolean trangThai = Boolean.TRUE;

    @PrePersist
    protected void onCreate() {
        if (this.trangThai == null) {
            this.trangThai = Boolean.TRUE;
        }
    }
}
