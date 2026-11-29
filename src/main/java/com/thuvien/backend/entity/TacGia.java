package com.thuvien.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "TAC_GIA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TacGia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "Id", nullable = false, updatable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "MaTacGia", length = 50, nullable = false, unique = true)
    private String code;

    @Column(name = "TenTacGia", nullable = false, columnDefinition = "NVARCHAR(150)")
    private String tenTacGia;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "QuocTich", columnDefinition = "NVARCHAR(100)")
    private String quocTich;

    @Column(name = "TieuSu", columnDefinition = "NVARCHAR(MAX)")
    private String tieuSu;

    @OneToMany(mappedBy = "tacGia", fetch = FetchType.LAZY)
    @Builder.Default
    private List<SachTacGia> sachTacGias = new ArrayList<>();
}
