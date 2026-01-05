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

    @Column(name = "DES_LOGRADOURO", length = 100, nullable = false)
    private String street;

    @Column(name = "DES_COMPLEMENTO", length = 75)
    private String complement;

    @Column(name = "NOM_BAIRRO", length = 75)
    private String neighborhood;

    @Column(name = "NUM_RESIDENCIA", length = 20)
    private String number;

    @Column(name = "NUM_CEP", length = 10, nullable = false)
    private String zipCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_CIDADE", nullable = false)
    private City city;
}
