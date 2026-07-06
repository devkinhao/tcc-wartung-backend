package com.engenhariamaas.wartung.domain.customer.dto.response;

import com.engenhariamaas.wartung.domain.customer.Customer;

public record CustomerSummaryResponseDTO(Long id, String legalName, String cnpj) {

    public CustomerSummaryResponseDTO(Customer customer) {
        this(customer.getId(), customer.getLegalName(), customer.getCnpj());
    }
}
