package com.engenhariamaas.inspection.domain.customer.dto.request;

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
}

