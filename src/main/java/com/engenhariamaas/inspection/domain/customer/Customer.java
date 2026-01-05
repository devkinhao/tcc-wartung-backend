package com.engenhariamaas.inspection.domain.customer;

import com.engenhariamaas.inspection.domain.address.Address;
import com.engenhariamaas.inspection.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.inspection.domain.inspection.Inspection;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Where;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CLIENTE")
@Where(clause = "LOG_ATIVO = true")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@EntityListeners(AuditingEntityListener.class)
public class Customer {

    @Id
    @Column(name = "COD_CLIENTE")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NOM_FANTASIA", length = 100)
    private String fantasyName;

    @Column(name = "NOM_RAZAO_SOCIAL", length = 100, nullable = false)
    private String legalName;

    @Column(name = "NUM_CNPJ_CLIENTE", length = 18, nullable = false)
    private String cnpj;

    @Embedded
    private Address address;

    @Column(name = "NUM_TELEFONE", length = 20)
    private String phone;

    @Column(name = "NUM_CELULAR", length = 20)
    private String mobilePhone;

    @Column(name = "DES_EMAIL", length = 75)
    private String email;

    @Column(name = "LOG_CLIENTE")
    private Boolean isCustomer = true;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_SELO_ABVTEX")
    private AbvtexSealType abvtexSeal;

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "DAT_ALTERACAO")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "COD_USUARIO_INSERIU", updatable = false)
    private Long createdBy;

    @LastModifiedBy
    @Column(name = "COD_USUARIO_ALTEROU")
    private Long updatedBy;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    private List<Inspection> inspections = new ArrayList<>();

}
