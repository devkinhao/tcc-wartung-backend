package com.engenhariamaas.inspection.domain.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AddressDTO(@NotBlank String street,
                         String complement,
                         String neighborhood,
                         String number,
                         @NotBlank @Pattern(regexp = "^\\d{2}\\.\\d{3}-\\d{3}$") String zipCode,
                         @NotNull Long cityId) {
}
