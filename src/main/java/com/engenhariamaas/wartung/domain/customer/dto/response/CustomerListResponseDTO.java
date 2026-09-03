package com.engenhariamaas.wartung.domain.customer.dto.response;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;

import java.time.LocalDate;

public record CustomerListResponseDTO(Long id,
                                      String legalName,
                                      String cnpj,
                                      String city,
                                      boolean isCustomer,
                                      boolean isActive,
                                      AbvtexSealType abvtexSeal,
                                      long activeInspections,
                                      LocalDate nextExpirationDate
                                      ) {
}
