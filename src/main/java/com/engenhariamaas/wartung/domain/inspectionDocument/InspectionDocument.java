package com.engenhariamaas.wartung.domain.inspectionDocument;

import com.engenhariamaas.wartung.domain.inspection.Inspection;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "INSPECAO_DOCUMENTO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class InspectionDocument {

    @Id
    @Column(name = "COD_DOCUMENTO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Rótulo livre opcional. O fluxo atual de upload não o coleta (usa o nome do arquivo). */
    @Column(name = "DES_DOCUMENTO", length = 50)
    private String description;

    @Column(name = "NOM_DOCUMENTO", length = 100, nullable = false)
    private String name;

    @Column(name = "TAM_DOCUMENTO", nullable = false)
    private int size;

    @Column(name = "CON_DOCUMENTO", columnDefinition = "bytea", nullable = false)
    private byte[] content;

    @Column(name = "DAT_UPLOAD_ARQUIVO", nullable = false)
    private LocalDateTime uploadDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_INSPECAO", nullable = false)
    private Inspection inspection;

}