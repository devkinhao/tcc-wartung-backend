package com.engenhariamaas.wartung.domain.address;

import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.city.City;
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

    /** Endereço informado na requisição, na cidade já resolvida. */
    public static Address of(AddressRequestDTO dto, City city) {
        return new Address(dto.street(), dto.complement(), dto.neighborhood(), dto.number(), dto.zipCode(), city);
    }
}
