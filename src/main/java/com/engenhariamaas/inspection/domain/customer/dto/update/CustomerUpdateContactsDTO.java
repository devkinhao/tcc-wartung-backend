package com.engenhariamaas.inspection.domain.customer.dto.update;

import jakarta.validation.constraints.Email;

public record CustomerUpdateContactsDTO(String phone,
                                        String mobilePhone,
                                        @Email String email
                                 ) {
}
