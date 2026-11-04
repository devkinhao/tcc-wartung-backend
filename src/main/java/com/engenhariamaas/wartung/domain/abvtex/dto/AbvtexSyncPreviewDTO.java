package com.engenhariamaas.wartung.domain.abvtex.dto;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;

import java.util.List;

/** O que a sincronização com a lista da ABVTEX faria, para o usuário conferir antes de confirmar. */
public record AbvtexSyncPreviewDTO(List<SealChange> sealUpdates,
                                     List<SealChange> removedFromList,
                                     List<NewCompany> newCompanies) {

    /** Empresa já cadastrada cujo selo muda; em {@code removedFromList} o selo novo é sempre NAO_POSSUI. */
    public record SealChange(Long customerId, String legalName, String cnpj, AbvtexSealType from, AbvtexSealType to) {
    }

    /** Empresa da lista, de uma cidade cadastrada no sistema, que ainda não foi cadastrada. */
    public record NewCompany(String cnpj, String legalName, String city, Long cityId, AbvtexSealType seal) {
    }
}
