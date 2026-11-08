package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocument;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "INSPECAO")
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

    /** Em espera: o cliente deixou a renovação para depois e há lembrete de contato marcado para um dia futuro. */
    @Formula("EXISTS (SELECT 1 FROM LEMBRETE r WHERE r.COD_INSPECAO = COD_INSPECAO AND r.LOG_CONCLUIDO = false "
            + "AND r.TIP_LEMBRETE = 'CONTACT' AND r.DAT_LEMBRETE > CURRENT_DATE)")
    private Boolean onHold;

    @Column(name = "DES_OBSERVACOES", length = 255)
    private String notes;

    @Column(name = "NUM_ART_CREASC", length = 20)
    private String artNumber;

    @Column(name = "NOM_FABRICANTE", length = 60)
    private String manufacturer;

    @Column(name = "NOM_MODELO", length = 60)
    private String model;

    @Column(name = "DES_CAPACIDADE", length = 30)
    private String capacity;

    @Column(name = "QTD_BOTIJOES")
    private Integer cylinderCount;

    @Column(name = "NUM_BTU")
    private Integer btu;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive = true;

    @Column(name = "LOG_RENOVADA")
    private Boolean isRenewed = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_MOTIVO_INATIVACAO", length = 30)
    private InspectionDeactivationReason deactivationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_ACOMPANHAMENTO", length = 30, nullable = false)
    private InspectionFollowUpStatus followUpStatus = InspectionFollowUpStatus.NO_FOLLOW_UP;

    @Column(name = "DAT_CLIENTE_AVISADO")
    private LocalDate customerNotifiedDate;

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

    /** Inspeção inativa fica congelada até ser reativada. */
    public void requireActive() {
        if (!Boolean.TRUE.equals(isActive)) {
            throw new BusinessException("Cannot change an inactive inspection. Reactivate it first.", "INSPECTION_INACTIVE");
        }
    }

    /** Inspeção renovada não reativa, mas ainda aceita anexar e remover documentos para poder ser excluída. */
    public void requireDocumentsEditable() {
        if (!Boolean.TRUE.equals(isRenewed)) {
            requireActive();
        }
    }

}