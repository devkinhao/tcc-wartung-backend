package com.engenhariamaas.wartung.domain.address.dto.response;

import com.engenhariamaas.wartung.domain.address.Address;
import com.engenhariamaas.wartung.domain.city.dto.response.CityResponseDTO;

public record AddressResponseDTO(String street,
                                 String complement,
                                 String neighborhood,
                                 String number,
                                 String zipCode,
                                 CityResponseDTO city) {

    public AddressResponseDTO(Address address) {
        this(address.getStreet(), address.getComplement(), address.getNeighborhood(), address.getNumber(), address.getZipCode(),
                new CityResponseDTO(address.getCity()));
    }
}