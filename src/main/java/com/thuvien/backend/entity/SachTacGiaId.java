package com.thuvien.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SachTacGiaId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "SachId", columnDefinition = "UNIQUEIDENTIFIER")
    private UUID sachId;

    @Column(name = "TacGiaId", columnDefinition = "UNIQUEIDENTIFIER")
    private UUID tacGiaId;
}
