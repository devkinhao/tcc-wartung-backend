package com.engenhariamaas.wartung.domain.legalentity;

import com.engenhariamaas.wartung.domain.address.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** Dados cadastrais que a empresa do sistema e as empresas clientes compartilham. */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
public abstract class LegalEntity {

    @Column(name = "NOM_FANTASIA", length = 100)
    private String fantasyName;

    @Column(name = "NOM_RAZAO_SOCIAL", length = 100, nullable = false)
    private String legalName;

    /** A coluna tem nome diferente em cada tabela, então cada entidade a define com AttributeOverride. */
    @Column(length = 18, nullable = false)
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
