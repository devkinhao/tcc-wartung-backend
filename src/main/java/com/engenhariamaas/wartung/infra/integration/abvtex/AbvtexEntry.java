package com.engenhariamaas.wartung.infra.integration.abvtex;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;

/**
 * Uma empresa da lista da ABVTEX. O endereço vem inteiro, em um texto só, que termina com a cidade;
 * {@code state} e {@code seal} são nulos quando a linha não pôde ser lida.
 */
public record AbvtexEntry(String cnpj, String state, String legalName, String address, AbvtexSealType seal) {
}
