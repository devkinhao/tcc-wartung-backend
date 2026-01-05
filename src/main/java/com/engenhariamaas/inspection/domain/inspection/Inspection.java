package com.engenhariamaas.inspection.domain.inspection;

import com.engenhariamaas.inspection.domain.customer.Customer;
import com.engenhariamaas.inspection.domain.inspectionDocument.InspectionDocument;
import com.engenhariamaas.inspection.domain.serviceType.ServiceType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Where;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "INSPECAO")
@Where(clause = "LOG_ATIVO = true")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@EntityListeners(AuditingEntityListener.class)
public class Inspection {

    @Id
    @Column(name = "COD_INSPECAO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DAT_INSPECAO", nullable = false)
    private LocalDate inspectionDate;

    @Column(name = "DAT_VENCIMENTO", nullable = false)
    private LocalDate expirationDate;

    @Column(name = "DES_OBSERVACOES", length = 100)
    private String notes;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive = true;

    @Column(name = "LOG_RENOVADA")
    private Boolean isRenewed = false;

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
    private List<InspectionDocument> documents = new ArrayList<>();

}