package com.engenhariamaas.inspection.domain.address.dto.response;

import com.engenhariamaas.inspection.domain.address.Address;
import com.engenhariamaas.inspection.domain.city.dto.response.CityResponseDTO;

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