package com.engenhariamaas.inspection.domain.inspection;

import com.engenhariamaas.inspection.domain.customer.Customer;
import com.engenhariamaas.inspection.domain.inspectionDocument.InspectionDocument;
import com.engenhariamaas.inspection.domain.serviceType.ServiceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "INSPECAO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@EntityListeners(AuditingEntityListener.class)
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

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "DAT_ALTERACAO")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_CLIENTE")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_SERVICO")
    private ServiceType serviceType;

    @CreatedBy
    @Column(name = "COD_USUARIO_INSERIU", updatable = false)
    private Long createdBy;

    @LastModifiedBy
    @Column(name = "COD_USUARIO_ALTEROU")
    private Long updatedBy;

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.PERSIST)
    private List<InspectionDocument> documents;

}