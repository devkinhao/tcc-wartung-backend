package com.engenhariamaas.wartung.domain.abvtex.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Andamento e resultado da última importação: os selos são atualizados de uma vez, as empresas novas são
 * cadastradas uma a uma e cada uma termina cadastrada ou com o motivo de não ter sido.
 */
public record AbvtexImportStatusDTO(State state, int total, int sealsUpdated, int sealsRemoved,
                                    List<ImportedCompany> imported, List<FailedCompany> failed) {

    public enum State { IDLE, RUNNING, FINISHED }

    /** Por que uma empresa nova não foi cadastrada, para o usuário decidir se cadastra à mão. */
    public enum FailureReason { MISSING_STREET, INVALID_ZIP_CODE, INVALID_DATA, NOT_FOUND_ON_RECEITA, UNAVAILABLE }

    public record ImportedCompany(Long customerId, String legalName, String cnpj, String city) {
    }

    public record FailedCompany(String cnpj, String legalName, String city, FailureReason reason) {
    }

    public static AbvtexImportStatusDTO idle() {
        return new AbvtexImportStatusDTO(State.IDLE, 0, 0, 0, List.of(), List.of());
    }

    public static AbvtexImportStatusDTO running(int total, int sealsUpdated, int sealsRemoved) {
        return new AbvtexImportStatusDTO(State.RUNNING, total, sealsUpdated, sealsRemoved, List.of(), List.of());
    }

    public AbvtexImportStatusDTO withImported(ImportedCompany company) {
        List<ImportedCompany> list = new ArrayList<>(imported);
        list.add(company);
        return new AbvtexImportStatusDTO(state, total, sealsUpdated, sealsRemoved, list, failed);
    }

    public AbvtexImportStatusDTO withFailed(FailedCompany company) {
        List<FailedCompany> list = new ArrayList<>(failed);
        list.add(company);
        return new AbvtexImportStatusDTO(state, total, sealsUpdated, sealsRemoved, imported, list);
    }

    public AbvtexImportStatusDTO finished() {
        return new AbvtexImportStatusDTO(State.FINISHED, total, sealsUpdated, sealsRemoved, imported, failed);
    }
}
