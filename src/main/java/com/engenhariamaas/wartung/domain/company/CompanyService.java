package com.engenhariamaas.wartung.domain.company;

import com.engenhariamaas.wartung.domain.address.Address;
import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.company.dto.request.CompanyUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.company.dto.response.CompanyResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private static final Long COMPANY_ID = 1L;

    private final CompanyRepository companyRepository;
    private final CityRepository cityRepository;

    @Transactional(readOnly = true)
    public CompanyResponseDTO getCompany() {
        return new CompanyResponseDTO(getCompanyEntity());
    }

    /** Para uso interno de outros serviços (ex: ReportService) que precisam da entidade, não do DTO. */
    @Transactional(readOnly = true)
    public Company getCompanyEntity() {
        return companyRepository.findById(COMPANY_ID)
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));
    }

    @Transactional
    public void updateCompany(CompanyUpdateRequestDTO dto) {

        Company company = companyRepository.findById(COMPANY_ID)
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));

        Address address = company.getAddress();
        if (address == null) {
            address = new Address();
        }

        AddressRequestDTO addrDto = dto.address();

        City city = cityRepository.findById(addrDto.cityId())
                .orElseThrow(() -> new EntityNotFoundException("City not found"));

        address.setStreet(addrDto.street());
        address.setComplement(addrDto.complement());
        address.setNeighborhood(addrDto.neighborhood());
        address.setNumber(addrDto.number());
        address.setZipCode(addrDto.zipCode());
        address.setCity(city);

        company.setFantasyName(dto.fantasyName());
        company.setLegalName(dto.legalName());
        company.setCnpj(dto.cnpj());
        company.setPhone(dto.phone());
        company.setMobilePhone(dto.mobilePhone());
        company.setEmail(dto.email());
        company.setAddress(address);
    }
}

