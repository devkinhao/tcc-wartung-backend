package com.engenhariamaas.inspection.domain.inspectionDocument;

import com.engenhariamaas.inspection.domain.inspection.Inspection;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "INSPECAO_DOCUMENTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class InspectionDocument {

    @Id
    @Column(name = "COD_DOCUMENTO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DES_DOCUMENTO")
    private String description;

    @Column(name = "NOM_DOCUMENTO")
    private String name;

    @Column(name = "TAM_DOCUMENTO")
    private int size;

    @Column(name = "CON_DOCUMENTO", columnDefinition = "bytea")
    private byte[] content;

    @Column(name = "DAT_UPLOAD_ARQUIVO")
    private LocalDateTime uploadDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_INSPECAO")
    private Inspection inspection;

}