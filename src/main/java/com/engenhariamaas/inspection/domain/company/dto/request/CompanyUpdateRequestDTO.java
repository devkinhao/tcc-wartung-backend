package com.engenhariamaas.inspection.domain.company.dto.request;

import com.engenhariamaas.inspection.domain.address.dto.request.AddressRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record CompanyUpdateRequestDTO(
                                    @Size(max = 100)String fantasyName,

                                    @NotBlank @Size(max = 100)
                                    String legalName,

                                    @NotBlank
                                    @Pattern(
                                            regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}",
                                            message = "CNPJ must be in the format 00.000.000/0000-00"
                                    )
                                    String cnpj,

                                    @NotNull @Valid
                                    AddressRequestDTO address,

                                    @Size(max = 20)
                                    String phone,

                                    @Size(max = 20)
                                    String mobilePhone,

                                    @Email @Size(max = 75)
                                    String email
                                    ) {
}

