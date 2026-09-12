package com.engenhariamaas.wartung.domain.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyReportItemDTO {

    private String legalName;
    private String fantasyName;
    private String cnpj;
    private String abvtexSeal;
    private Boolean isCustomer;

    private String phone;
    private String mobilePhone;
    private String email;

    private String street;
    private String number;
    private String complement;
    private String neighborhood;
    private String zipCode;
    private String city;
}
