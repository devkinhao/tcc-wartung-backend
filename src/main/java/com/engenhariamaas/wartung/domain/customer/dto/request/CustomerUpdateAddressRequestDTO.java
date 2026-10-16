package com.engenhariamaas.wartung.domain.customer.dto.request;

import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CustomerUpdateAddressRequestDTO(@NotBlank String street,
                                              String complement,
                                              String neighborhood,
                                              String number,
                                              @NotBlank
                                              @Pattern(
                                                      regexp = "^\\d{5}-\\d{3}$",
                                                      message = "CEP must be in the format XXXXX-XXX"
                                              )
                                              String zipCode,
                                              @NotNull Long cityId) {

    /** Campo opcional em branco é gravado como nulo, para não ficar apenas um espaço no banco. */
    public CustomerUpdateAddressRequestDTO {
        complement = StringUtils.blankToNull(complement);
        neighborhood = StringUtils.blankToNull(neighborhood);
        number = StringUtils.blankToNull(number);
    }
}
