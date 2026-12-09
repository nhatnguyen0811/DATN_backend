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
public class NhaCungCapSachId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "NhaCungCapId", columnDefinition = "UNIQUEIDENTIFIER")
    private UUID nhaCungCapId;

    @Column(name = "SachId", columnDefinition = "UNIQUEIDENTIFIER")
    private UUID sachId;
}

