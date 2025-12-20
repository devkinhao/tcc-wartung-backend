package com.engenhariamaas.inspection.domain.customer;

import com.engenhariamaas.inspection.domain.address.Address;
import com.engenhariamaas.inspection.domain.city.City;
import com.engenhariamaas.inspection.domain.city.CityRepository;
import com.engenhariamaas.inspection.domain.customer.dto.CustomerDetailResponseDTO;
import com.engenhariamaas.inspection.domain.customer.dto.CustomerListResponseDTO;
import com.engenhariamaas.inspection.domain.customer.dto.CustomerCreateDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CityRepository cityRepository;

    public CustomerDetailResponseDTO findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        return new CustomerDetailResponseDTO(customer);
    }

    public Page<CustomerListResponseDTO> findAll(Pageable pageable) {
        return customerRepository.findCustomerListNative(pageable)
                .map(p -> new CustomerListResponseDTO(
                        p.getId(),
                        p.getLegalName(),
                        p.getCnpj(),
                        p.getCity(),
                        p.getIsCustomer(),
                        AbvtexSealType.valueOf(p.getAbvtexSeal()),
                        p.getActiveInspections(),
                        p.getNextExpirationDate()
                ));
    }

    @Transactional
    public CustomerDetailResponseDTO create(CustomerCreateDTO dto) {
        Customer customer = new Customer();
        mapDtoToEntity(dto, customer);

        Customer saved = customerRepository.save(customer);
        return new CustomerDetailResponseDTO(saved);
    }

    @Transactional
    public CustomerDetailResponseDTO update(Long id, CustomerCreateDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        mapDtoToEntity(dto, customer);

        Customer updated = customerRepository.save(customer);
        return new CustomerDetailResponseDTO(updated);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        customer.setIsActive(false);
    }

    // Converter DTO para entidade
    private void mapDtoToEntity(CustomerCreateDTO dto, Customer customer) {
        customer.setTradeName(dto.tradeName());
        customer.setLegalName(dto.legalName());
        customer.setCnpj(dto.cnpj());
        customer.setPhone(dto.phone());
        customer.setMobilePhone(dto.mobilePhone());
        customer.setEmail(dto.email());
        customer.setAbvtexSeal(dto.abvtexSeal());

        City city = cityRepository.findById(dto.address().cityId())
                .orElseThrow(() -> new EntityNotFoundException("Cidade não encontrada"));

        Address address = customer.getAddress() != null
                ? customer.getAddress()
                : new Address();

        address.setStreet(dto.address().street());
        address.setComplement(dto.address().complement());
        address.setNeighborhood(dto.address().neighborhood());
        address.setNumber(dto.address().number());
        address.setZipCode(dto.address().zipCode());
        address.setCity(city);

        customer.setAddress(address);
    }

}

