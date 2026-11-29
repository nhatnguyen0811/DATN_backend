package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "THE_LOAI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheLoai {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaTheLoai", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenTheLoai", nullable = false, unique = true, columnDefinition = "NVARCHAR(100)")
    private String tenTheLoai;

    @Column(name = "MoTa", columnDefinition = "NVARCHAR(255)")
    private String moTa;

    @OneToMany(mappedBy = "theLoai", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Sach> danhSachSach = new ArrayList<>();
}
