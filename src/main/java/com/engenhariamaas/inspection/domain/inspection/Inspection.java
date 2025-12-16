package com.engenhariamaas.inspection.domain.inspection;

import com.engenhariamaas.inspection.domain.customer.Customer;
import com.engenhariamaas.inspection.domain.inspectionDocument.InspectionDocument;
import com.engenhariamaas.inspection.domain.serviceType.ServiceType;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "INSPECAO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Inspection {

    @Id
    @Column(name = "COD_INSPECAO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DAT_INSPECAO")
    private LocalDate inspectionDate;

    @Column(name = "DAT_VENCIMENTO")
    private LocalDate expirationDate;

    @Column(name = "DES_OBSERVACOES")
    private String notes;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive;

    @Column(name = "LOG_RENOVADA")
    private Boolean isRenewed;

    @Column(name = "DAT_INSERCAO")
    private Timestamp createdAt;

    @Column(name = "DAT_ALTERACAO")
    private Timestamp updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_CLIENTE")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_SERVICO")
    private ServiceType serviceType;

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.PERSIST)
    private List<InspectionDocument> documents;

}