package com.engenhariamaas.wartung.domain.company;

import com.engenhariamaas.wartung.domain.legalentity.LegalEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EMPRESA")
@AttributeOverride(name = "cnpj", column = @Column(name = "NUM_CNPJ_EMPRESA", length = 18, nullable = false))
@Getter
@Setter
@NoArgsConstructor
public class Company extends LegalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_EMPRESA")
    private Long id;

}
