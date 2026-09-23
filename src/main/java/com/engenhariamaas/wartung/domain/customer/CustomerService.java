package com.engenhariamaas.wartung.domain.customer;

import com.engenhariamaas.wartung.domain.address.Address;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerCreateRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateAddressRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateContactsRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateGeneralRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.response.CustomerDetailResponseDTO;
import com.engenhariamaas.wartung.domain.customer.dto.response.CustomerListResponseDTO;
import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.inspection.InspectionService;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CityRepository cityRepository;
    private final UserRepository userRepository;
    private final InspectionRepository inspectionRepository;
    private final InspectionService inspectionService;

    @Transactional(readOnly = true)
    public CustomerDetailResponseDTO findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        return toDetailDTO(customer);
    }

    public Page<CustomerListResponseDTO> findAll(String search, String city, Boolean isCustomer, Boolean isActive, Integer month, Pageable pageable) {
        String searchParam = StringUtils.blankToNull(search);
        String cityParam = StringUtils.blankToNull(city);

        return customerRepository.findCustomerListNative(searchParam, cityParam, isCustomer, isActive, month, pageable)
                .map(p -> new CustomerListResponseDTO(
                        p.getId(),
                        p.getLegalName(),
                        p.getCnpj(),
                        p.getCity(),
                        p.getIsCustomer(),
                        Boolean.TRUE.equals(p.getIsActive()),
                        p.getAbvtexSeal() != null ? AbvtexSealType.valueOf(p.getAbvtexSeal()) : AbvtexSealType.NAO_POSSUI,
                        p.getActiveInspections(),
                        p.getNextExpirationDate()
                ));
    }

    @Transactional
    public CustomerDetailResponseDTO create(CustomerCreateRequestDTO dto) {
        if (customerRepository.existsByCnpj(dto.cnpj())) {
            throw new BusinessException("CNPJ already exists", "CNPJ_ALREADY_EXISTS");
        }

        Customer customer = createEntityFromDto(dto);
        customerRepository.save(customer);

        return toDetailDTO(customer);
    }

    @Transactional
    public CustomerDetailResponseDTO updateGeneral(Long id, CustomerUpdateGeneralRequestDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        boolean wasCustomer = Boolean.TRUE.equals(customer.getIsCustomer());

        requireCnpjAvailable(dto.cnpj(), customer);

        applyGeneralUpdate(dto, customer);

        if (wasCustomer && !Boolean.TRUE.equals(customer.getIsCustomer())) {
            inspectionService.deactivateAllByCustomerId(id, InspectionDeactivationReason.CUSTOMER_INACTIVATED);
        }

        customerRepository.saveAndFlush(customer);
        return toDetailDTO(customer);
    }

    @Transactional
    public CustomerDetailResponseDTO updateContacts(Long id, CustomerUpdateContactsRequestDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        applyContactsUpdate(dto, customer);

        customerRepository.saveAndFlush(customer);
        return toDetailDTO(customer);
    }

    @Transactional
    public CustomerDetailResponseDTO updateAddress(Long id, CustomerUpdateAddressRequestDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        applyAddressUpdate(dto, customer);

        City city = cityRepository.findById(dto.cityId())
                .orElseThrow(() -> new EntityNotFoundException("City not found"));

        customer.getAddress().setCity(city);

        customerRepository.saveAndFlush(customer);
        return toDetailDTO(customer);
    }

    /**
     * Desativa a empresa diretamente pelo cadastro (sem passar por uma inspeção com
     * motivo "Empresa encerrou as atividades") — mesmo efeito colateral de
     * InspectionService#applyCompanyLevelDeactivation: deixa de ser cliente e todas
     * as inspeções ativas dela são encerradas.
     */
    @Transactional
    public CustomerDetailResponseDTO deactivate(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        customer.setIsActive(false);
        customer.setIsCustomer(false);
        customerRepository.saveAndFlush(customer);

        inspectionService.deactivateAllByCustomerId(id, InspectionDeactivationReason.COMPANY_CLOSED);

        return toDetailDTO(customer);
    }

    /**
     * Reverte a desativação. Não reativa as inspeções que foram encerradas junto —
     * cada uma delas é reativada individualmente, se for o caso.
     */
    @Transactional
    public CustomerDetailResponseDTO reactivate(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        customer.setIsActive(true);
        customer.setIsCustomer(true);
        customerRepository.saveAndFlush(customer);

        return toDetailDTO(customer);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        if (inspectionRepository.existsByCustomerId(id)) {
            throw new BusinessException("Cannot delete a company with linked inspections. Remove the inspections first.", "CUSTOMER_HAS_INSPECTIONS");
        }

        customerRepository.delete(customer);
    }

    /* DTO to Entity converters */

    private Customer createEntityFromDto(CustomerCreateRequestDTO dto) {
        Customer customer = new Customer();

        customer.setFantasyName(dto.fantasyName());
        customer.setLegalName(dto.legalName());
        customer.setCnpj(dto.cnpj());
        customer.setPhone(dto.phone());
        customer.setMobilePhone(dto.mobilePhone());
        customer.setEmail(dto.email());
        customer.setAbvtexSeal(dto.abvtexSeal());

        City city = cityRepository.findById(dto.address().cityId())
                .orElseThrow(() -> new EntityNotFoundException("City not found"));

        Address address = new Address();
        address.setStreet(dto.address().street());
        address.setComplement(dto.address().complement());
        address.setNeighborhood(dto.address().neighborhood());
        address.setNumber(dto.address().number());
        address.setZipCode(dto.address().zipCode());
        address.setCity(city);

        customer.setAddress(address);

        return customer;
    }

    private void applyGeneralUpdate(CustomerUpdateGeneralRequestDTO dto, Customer customer) {
        customer.setFantasyName(dto.fantasyName());
        customer.setLegalName(dto.legalName());
        customer.setCnpj(dto.cnpj());
        customer.setIsCustomer(dto.isCustomer());
        customer.setAbvtexSeal(dto.abvtexSeal());
    }

    /** Empresa desativada (LOG_ATIVO = false) é somente leitura. */
    private void requireCustomerActive(Customer customer) {
        if (!Boolean.TRUE.equals(customer.getIsActive())) {
            throw new BusinessException("Cannot edit a deactivated company", "CUSTOMER_INACTIVE");
        }
    }

    /** O CNPJ só pode mudar para um valor ainda não usado por outra empresa. */
    private void requireCnpjAvailable(String cnpj, Customer customer) {
        if (!cnpj.equals(customer.getCnpj()) && customerRepository.existsByCnpj(cnpj)) {
            throw new BusinessException("CNPJ already exists", "CNPJ_ALREADY_EXISTS");
        }
    }

    private void applyContactsUpdate(CustomerUpdateContactsRequestDTO dto, Customer customer) {
        customer.setPhone(dto.phone());
        customer.setMobilePhone(dto.mobilePhone());
        customer.setEmail(dto.email());
    }

    private void applyAddressUpdate(CustomerUpdateAddressRequestDTO dto, Customer customer) {
        Address address = customer.getAddress();
        if (address == null) {
            address = new Address();
            customer.setAddress(address);
        }

        address.setStreet(dto.street());
        address.setComplement(dto.complement());
        address.setNeighborhood(dto.neighborhood());
        address.setNumber(dto.number());
        address.setZipCode(dto.zipCode());
    }

    private CustomerDetailResponseDTO toDetailDTO(Customer customer) {
        return new CustomerDetailResponseDTO(
                customer,
                usernameOf(customer.getCreatedBy()),
                usernameOf(customer.getUpdatedBy()));
    }

    private String usernameOf(Long userId) {
        if (userId == null) return null;
        return userRepository.findById(userId).map(User::getUsername).orElse(null);
    }
}

