package com.engenhariamaas.wartung.domain.address.dto.request;

import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequestDTO(@NotBlank @Size(max = 100) String street,
                                @Size(max = 75) String complement,
                                @Size(max = 75) String neighborhood,
                                @Size(max = 20) String number,
                                @NotBlank
                                @Pattern(
                                        regexp = "^\\d{5}-\\d{3}$",
                                        message = "CEP must be in the format XXXXX-XXX"
                                )
                                String zipCode,
                                @NotNull Long cityId) {

    /** Campo opcional em branco é gravado como nulo, para não ficar apenas um espaço no banco. */
    public AddressRequestDTO {
        complement = StringUtils.blankToNull(complement);
        neighborhood = StringUtils.blankToNull(neighborhood);
        number = StringUtils.blankToNull(number);
    }
}
