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
import com.engenhariamaas.wartung.domain.reminder.ReminderService;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.persistence.EntityNotFoundException;
import com.engenhariamaas.wartung.infra.logging.FieldChanges;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CityRepository cityRepository;
    private final InspectionRepository inspectionRepository;
    private final InspectionService inspectionService;
    private final ReminderService reminderService;

    @Transactional(readOnly = true)
    public CustomerDetailResponseDTO findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        return toDetailDTO(customer);
    }

    public Page<CustomerListResponseDTO> findAll(String search, String city, Boolean isCustomer, Boolean isActive, Pageable pageable) {
        String searchParam = StringUtils.blankToNull(search);
        String cityParam = StringUtils.blankToNull(city);

        return customerRepository.findCustomerListNative(searchParam, cityParam, isCustomer, isActive, pageable)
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
        return register(dto, true);
    }

    /** Cadastra uma empresa que ainda não é cliente, como as que vêm da lista da ABVTEX. */
    @Transactional
    public CustomerDetailResponseDTO createNonCustomer(CustomerCreateRequestDTO dto) {
        return register(dto, false);
    }

    @Transactional
    public void updateAbvtexSeals(Map<Long, AbvtexSealType> sealsById) {
        customerRepository.findAllById(sealsById.keySet())
                .forEach(customer -> customer.setAbvtexSeal(sealsById.get(customer.getId())));

        log.info("ABVTEX seal updated for {} company(ies)", sealsById.size());
    }

    private CustomerDetailResponseDTO register(CustomerCreateRequestDTO dto, boolean isCustomer) {
        if (customerRepository.existsByCnpj(dto.cnpj())) {
            throw new BusinessException("CNPJ already exists", "CNPJ_ALREADY_EXISTS");
        }

        Customer customer = createEntityFromDto(dto);
        customer.setIsCustomer(isCustomer);
        customerRepository.save(customer);

        log.info("Company registered: '{}' (id={}, CNPJ {})",
                customer.getLegalName(), customer.getId(), customer.getCnpj());

        return toDetailDTO(customer);
    }

    @Transactional
    public CustomerDetailResponseDTO updateGeneral(Long id, CustomerUpdateGeneralRequestDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        boolean wasCustomer = Boolean.TRUE.equals(customer.getIsCustomer());

        requireCnpjAvailable(dto.cnpj(), customer);

        FieldChanges changes = new FieldChanges()
                .compare("trade name", customer.getFantasyName(), dto.fantasyName())
                .compare("legal name", customer.getLegalName(), dto.legalName())
                .compare("CNPJ", customer.getCnpj(), dto.cnpj())
                .compare("is customer", customer.getIsCustomer(), dto.isCustomer())
                .compare("ABVTEX seal", customer.getAbvtexSeal(), dto.abvtexSeal());

        applyGeneralUpdate(dto, customer);

        if (wasCustomer && !Boolean.TRUE.equals(customer.getIsCustomer())) {
            inspectionService.deactivateAllByCustomerId(id, InspectionDeactivationReason.CUSTOMER_INACTIVATED);
        }

        customerRepository.saveAndFlush(customer);

        logChanges("General data", customer, id, changes);

        return toDetailDTO(customer);
    }

    @Transactional
    public CustomerDetailResponseDTO updateContacts(Long id, CustomerUpdateContactsRequestDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        FieldChanges changes = new FieldChanges()
                .compare("phone", customer.getPhone(), dto.phone())
                .compare("mobile phone", customer.getMobilePhone(), dto.mobilePhone())
                .compare("email", customer.getEmail(), dto.email());

        applyContactsUpdate(dto, customer);

        customerRepository.saveAndFlush(customer);

        logChanges("Contacts", customer, id, changes);

        return toDetailDTO(customer);
    }

    @Transactional
    public CustomerDetailResponseDTO updateAddress(Long id, CustomerUpdateAddressRequestDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        Address previousAddress = customer.getAddress();
        FieldChanges changes = new FieldChanges()
                .compare("street", previousAddress != null ? previousAddress.getStreet() : null, dto.street())
                .compare("number", previousAddress != null ? previousAddress.getNumber() : null, dto.number())
                .compare("complement", previousAddress != null ? previousAddress.getComplement() : null, dto.complement())
                .compare("neighborhood", previousAddress != null ? previousAddress.getNeighborhood() : null, dto.neighborhood())
                .compare("zip code", previousAddress != null ? previousAddress.getZipCode() : null, dto.zipCode());

        applyAddressUpdate(dto, customer);

        City city = cityRepository.findById(dto.cityId())
                .orElseThrow(() -> new EntityNotFoundException("City not found"));

        City previousCity = previousAddress != null ? previousAddress.getCity() : null;
        changes.compare("city",
                previousCity != null ? previousCity.getName() : null,
                city.getName());

        customer.getAddress().setCity(city);

        customerRepository.saveAndFlush(customer);

        logChanges("Address", customer, id, changes);

        return toDetailDTO(customer);
    }

    /** Desativa a empresa: deixa de ser cliente e todas as inspeções ativas dela são encerradas. */
    @Transactional
    public CustomerDetailResponseDTO deactivate(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        customer.setIsActive(false);
        customer.setIsCustomer(false);
        customerRepository.saveAndFlush(customer);

        inspectionService.deactivateAllByCustomerId(id, InspectionDeactivationReason.COMPANY_CLOSED);

        log.info("Company deactivated: '{}' (id={}) - linked inspections were also deactivated",
                customer.getLegalName(), id);

        return toDetailDTO(customer);
    }

    /** Não reativa as inspeções encerradas junto; cada uma é reativada individualmente. */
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

        if (reminderService.hasPendingByCustomerId(id)) {
            throw new BusinessException("Cannot delete a company with pending reminders. Complete or delete them first.", "CUSTOMER_HAS_ACTIVE_REMINDERS");
        }

        // Os lembretes concluídos são só histórico e saem com a empresa.
        reminderService.deleteByCustomerId(id);

        // Exclusão definitiva: este log é o único rastro de quem excluiu a empresa (usuário vem do MDC).
        customerRepository.delete(customer);

        log.info("Company DELETED: '{}' (id={}, CNPJ {})",
                customer.getLegalName(), id, customer.getCnpj());
    }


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

    /** Salvar sem alterar nada é comum na interface e não deve gerar log. */
    private void logChanges(String section, Customer customer, Long id, FieldChanges changes) {
        if (changes.hasChanges()) {
            log.info("{} of company '{}' (id={}) changed: {}",
                    section, customer.getLegalName(), id, changes);
        }
    }

    private void applyGeneralUpdate(CustomerUpdateGeneralRequestDTO dto, Customer customer) {
        customer.setFantasyName(dto.fantasyName());
        customer.setLegalName(dto.legalName());
        customer.setCnpj(dto.cnpj());
        customer.setIsCustomer(dto.isCustomer());
        customer.setAbvtexSeal(dto.abvtexSeal());
    }

    private void requireCustomerActive(Customer customer) {
        if (!Boolean.TRUE.equals(customer.getIsActive())) {
            throw new BusinessException("Cannot edit a deactivated company", "CUSTOMER_INACTIVE");
        }
    }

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
        return new CustomerDetailResponseDTO(customer);
    }
}

