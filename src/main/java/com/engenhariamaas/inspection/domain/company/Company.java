package com.engenhariamaas.inspection.domain.company;

import com.engenhariamaas.inspection.domain.address.Address;
import com.engenhariamaas.inspection.domain.city.City;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "EMPRESA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_EMPRESA")
    private Long id;

    @Column(name = "NOM_FANTASIA", length = 100)
    private String fantasyName;

    @Column(name = "NOM_RAZAO_SOCIAL", length = 100, nullable = false)
    private String legalName;

    @Column(name = "NUM_CNPJ_EMPRESA", length = 18, nullable = false)
    private String cnpj;

    @Embedded
    private Address address;

    @Column(name = "NUM_TELEFONE", length = 20)
    private String phone;

    @Column(name = "NUM_CELULAR", length = 20)
    private String mobilePhone;

    @Column(name = "DES_EMAIL", length = 75)
    private String email;

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "DAT_ALTERACAO")
    private LocalDateTime updatedAt;

}
