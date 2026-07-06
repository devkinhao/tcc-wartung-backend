package com.engenhariamaas.wartung.domain.customer.dto.request;

import jakarta.validation.constraints.Email;

public record CustomerUpdateContactsRequestDTO(String phone,
                                               String mobilePhone,
                                               @Email String email
                                 ) {
}
