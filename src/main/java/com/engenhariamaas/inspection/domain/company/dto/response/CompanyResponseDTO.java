package com.engenhariamaas.inspection.domain.company.dto.response;

import com.engenhariamaas.inspection.domain.address.dto.response.AddressResponseDTO;
import com.engenhariamaas.inspection.domain.company.Company;

public record CompanyResponseDTO(
        Long id,
        String fantasyName,
        String legalName,
        String cnpj,
        AddressResponseDTO address,
        String phone,
        String mobile,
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

