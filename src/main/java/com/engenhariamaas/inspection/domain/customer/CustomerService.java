package com.engenhariamaas.inspection.domain.customer;

import com.engenhariamaas.inspection.domain.customer.dto.CustomerDetailResponseDTO;
import com.engenhariamaas.inspection.domain.customer.dto.CustomerListResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public CustomerDetailResponseDTO findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        return new CustomerDetailResponseDTO(customer);
    }

    public List<CustomerListResponseDTO> findAll() {
        return customerRepository.findCustomerListNative()
                .stream()
                .map(p -> new CustomerListResponseDTO(
                        p.getId(),
                        p.getCnpj(),
                        p.getCity(),
                        p.getIsCustomer(),
                        AbvtexSealType.valueOf(p.getAbvtexSeal()),
                        p.getActiveInspections(),
                        p.getNextExpirationDate()
                ))
                .toList();
    }

}

