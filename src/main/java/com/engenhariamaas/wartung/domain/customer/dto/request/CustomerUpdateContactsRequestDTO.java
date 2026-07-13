package com.engenhariamaas.wartung.domain.customer.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

public record CustomerUpdateContactsRequestDTO(@Pattern(
                                                       regexp = "\\(\\d{2}\\) \\d{4}-\\d{4}",
                                                       message = "Phone must be in the format (00) 0000-0000"
                                               )
                                               String phone,
                                               @Pattern(
                                                       regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}",
                                                       message = "Mobile phone must be in the format (00) 00000-0000"
                                               )
                                               String mobilePhone,
                                               @Email String email
                                 ) {
}
