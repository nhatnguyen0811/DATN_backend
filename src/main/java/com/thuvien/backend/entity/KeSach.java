package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "KE_SACH")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeSach {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaKe", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenKe", nullable = false, unique = true, columnDefinition = "NVARCHAR(100)")
    private String tenKe;

    @Column(name = "KhuVuc", columnDefinition = "NVARCHAR(100)")
    private String khuVuc;

    @Column(name = "SucChua", nullable = false)
    private Integer sucChua;

    @Column(name = "MoTa", columnDefinition = "NVARCHAR(255)")
    private String moTa;

    @PrePersist
    public void prePersist() {
        if (this.sucChua == null) {
            this.sucChua = 50;
        }
    }
}

