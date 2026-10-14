package com.engenhariamaas.wartung.domain.customer;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;

/** Dados mínimos da empresa para conferir o selo contra a lista da ABVTEX. */
public interface CustomerSealProjection {

    Long getId();
    String getCnpj();
    String getLegalName();
    AbvtexSealType getAbvtexSeal();
}
