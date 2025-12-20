package com.engenhariamaas.inspection.domain.address;

import com.engenhariamaas.inspection.domain.city.City;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    @Column(name = "DES_LOGRADOURO")
    private String street;

    @Column(name = "DES_COMPLEMENTO")
    private String complement;

    @Column(name = "NOM_BAIRRO")
    private String neighborhood;

    @Column(name = "NUM_RESIDENCIA")
    private String number;

    @Column(name = "NUM_CEP")
    private String zipCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_CIDADE")
    private City city;
}
