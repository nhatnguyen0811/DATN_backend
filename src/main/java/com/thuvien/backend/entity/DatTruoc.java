package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "DAT_TRUOC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatTruoc {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaDatTruoc", length = 50, nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BanDocId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private BanDoc banDoc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SachId", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private Sach sach;

    @Column(name = "NgayDat", nullable = false)
    private LocalDate ngayDat;

    @Column(name = "HanNhan")
    private LocalDate hanNhan;

    @Column(name = "TrangThai", nullable = false, columnDefinition = "NVARCHAR(30)")
    @Builder.Default
    private String trangThai = "Đang chờ";

    @PrePersist
    protected void onCreate() {
        if (this.ngayDat == null) {
            this.ngayDat = LocalDate.now();
        }
        if (this.trangThai == null || this.trangThai.isBlank()) {
            this.trangThai = "Đang chờ";
        }
    }
}
