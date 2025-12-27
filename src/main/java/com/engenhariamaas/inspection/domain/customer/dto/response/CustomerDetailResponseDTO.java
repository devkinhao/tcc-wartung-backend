package com.engenhariamaas.inspection.domain.customer.dto.response;

import com.engenhariamaas.inspection.domain.address.dto.AddressResponseDTO;
import com.engenhariamaas.inspection.domain.customer.AbvtexSealType;
import com.engenhariamaas.inspection.domain.customer.Customer;

public record CustomerDetailResponseDTO(Long id,
                                        String tradeName,
                                        String legalName,
                                        String cnpj,
                                        String phone,
                                        String mobilePhone,
                                        String email,
                                        Boolean isCustomer,
                                        AbvtexSealType abvtexSeal,
                                        AddressResponseDTO address
                                        ) {

    public CustomerDetailResponseDTO(Customer customer) {
        this(customer.getId(),
                customer.getTradeName(),
                customer.getLegalName(),
                customer.getCnpj(),
                customer.getPhone(),
                customer.getMobilePhone(),
                customer.getEmail(),
                customer.getIsCustomer(),
                customer.getAbvtexSeal(),
                new AddressResponseDTO(customer.getAddress()));

    }
}
