package com.engenhariamaas.wartung.domain.company;

import com.engenhariamaas.wartung.domain.address.Address;
import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.company.dto.request.CompanyUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.company.dto.response.CompanyResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import com.engenhariamaas.wartung.infra.logging.FieldChanges;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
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

        // Dados da própria Engenharia Maas: aparecem no cabeçalho dos relatórios em PDF
        // entregues aos clientes, por isso vale saber quando e o que mudou.
        FieldChanges changes = new FieldChanges()
                .compare("nome fantasia", company.getFantasyName(), dto.fantasyName())
                .compare("razão social", company.getLegalName(), dto.legalName())
                .compare("CNPJ", company.getCnpj(), dto.cnpj())
                .compare("telefone", company.getPhone(), dto.phone())
                .compare("celular", company.getMobilePhone(), dto.mobilePhone())
                .compare("e-mail", company.getEmail(), dto.email());

        company.setFantasyName(dto.fantasyName());
        company.setLegalName(dto.legalName());
        company.setCnpj(dto.cnpj());
        company.setPhone(dto.phone());
        company.setMobilePhone(dto.mobilePhone());
        company.setEmail(dto.email());
        company.setAddress(address);

        if (changes.hasChanges()) {
            log.info("Dados da empresa alterados: {}", changes);
        }
    }
}

