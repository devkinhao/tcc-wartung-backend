package com.engenhariamaas.inspection.domain.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Linha do Relatório 1 — Empresas.
 *
 * Campos públicos com getter/setter Lombok para que o JasperReports
 * consiga acessá-los via reflexão (JRBeanCollectionDataSource).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyReportItemDTO {

    // Dados gerais
    private String legalName;
    private String fantasyName;
    private String cnpj;
    private String abvtexSeal;
    private Boolean isCustomer;

    // Contatos
    private String phone;
    private String mobilePhone;
    private String email;

    // Endereço
    private String street;
    private String number;
    private String complement;
    private String neighborhood;
    private String zipCode;
    private String city;
}
