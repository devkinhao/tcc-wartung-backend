package com.engenhariamaas.wartung.domain.company.dto.request;

import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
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

                                    @Pattern(
                                            regexp = "\\(\\d{2}\\) \\d{4}-\\d{4}",
                                            message = "Phone must be in the format (00) 0000-0000"
                                    )
                                    String phone,

                                    @Pattern(
                                            regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}",
                                            message = "Mobile phone must be in the format (00) 00000-0000"
                                    )
                                    String mobilePhone,

                                    @Email @Size(max = 75)
                                    String email
                                    ) {
}

