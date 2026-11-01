package com.engenhariamaas.wartung.domain.company.dto.response;

import com.engenhariamaas.wartung.domain.address.dto.response.AddressResponseDTO;
import com.engenhariamaas.wartung.domain.company.Company;

public record CompanyResponseDTO(
        Long id,
        String fantasyName,
        String legalName,
        String cnpj,
        AddressResponseDTO address,
        String phone,
        String mobilePhone,
        String email
) {

    public CompanyResponseDTO(Company company) {
        this(
                company.getId(),
                company.getFantasyName(),
                company.getLegalName(),
                company.getCnpj(),
                company.getAddress() != null
                        ? new AddressResponseDTO(company.getAddress())
                        : null,
                company.getPhone(),
                company.getMobilePhone(),
                company.getEmail()
        );
    }
}

