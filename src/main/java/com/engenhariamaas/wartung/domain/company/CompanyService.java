package com.engenhariamaas.wartung.domain.company;

import com.engenhariamaas.wartung.domain.address.Address;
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

        Company company = getCompanyEntity();

        City city = cityRepository.findById(dto.address().cityId())
                .orElseThrow(() -> new EntityNotFoundException("City not found"));

        // Aparecem no cabeçalho dos relatórios PDF entregues aos clientes.
        FieldChanges changes = new FieldChanges()
                .compare("trade name", company.getFantasyName(), dto.fantasyName())
                .compare("legal name", company.getLegalName(), dto.legalName())
                .compare("CNPJ", company.getCnpj(), dto.cnpj())
                .compare("phone", company.getPhone(), dto.phone())
                .compare("mobile phone", company.getMobilePhone(), dto.mobilePhone())
                .compare("email", company.getEmail(), dto.email());

        company.setFantasyName(dto.fantasyName());
        company.setLegalName(dto.legalName());
        company.setCnpj(dto.cnpj());
        company.setPhone(dto.phone());
        company.setMobilePhone(dto.mobilePhone());
        company.setEmail(dto.email());
        company.setAddress(Address.of(dto.address(), city));

        if (changes.hasChanges()) {
            log.info("Company data changed: {}", changes);
        }
    }
}

