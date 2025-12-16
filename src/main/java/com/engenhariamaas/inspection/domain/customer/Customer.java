package com.engenhariamaas.inspection.domain.customer;

import com.engenhariamaas.inspection.domain.address.Address;
import com.engenhariamaas.inspection.domain.inspection.Inspection;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "CLIENTE")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Customer {

    @Id
    @Column(name = "COD_CLIENTE")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NOM_FANTASIA")
    private String tradeName;

    @Column(name = "NOM_RAZAO_SOCIAL")
    private String legalName;

    @Column(name = "NUM_CNPJ_CLIENTE")
    private String cnpj;

    @Column(name = "NUM_TELEFONE")
    private String phone;

    @Column(name = "NUM_CELULAR")
    private String mobilePhone;

    @Column(name = "DES_EMAIL")
    private String email;

    @Column(name = "LOG_CLIENTE")
    private Boolean isCustomer;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_SELO_ABVTEX")
    private AbvtexSealType abvtexSeal;

    @Column(name = "DAT_INSERCAO")
    private Timestamp createdAt;

    @Column(name = "DAT_ALTERACAO")
    private Timestamp updatedAt;

    @Embedded
    private Address address;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    private List<Inspection> inspections;

}
