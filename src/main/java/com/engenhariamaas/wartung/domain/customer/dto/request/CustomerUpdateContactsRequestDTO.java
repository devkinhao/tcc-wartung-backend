package com.engenhariamaas.wartung.domain.customer.dto.request;

import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
                                               @Email @Size(max = 75) String email
                                 ) {

    /** Campo opcional em branco é gravado como vazio, para não ficar apenas um espaço no banco. */
    public CustomerUpdateContactsRequestDTO {
        phone = StringUtils.blankToNull(phone);
        mobilePhone = StringUtils.blankToNull(mobilePhone);
        email = StringUtils.blankToNull(email);
    }
}
