package com.engenhariamaas.wartung.domain.abvtex.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Andamento e resultado da última sincronização: os selos são atualizados de uma vez, as empresas novas são
 * cadastradas uma a uma e cada uma termina cadastrada ou com o motivo de não ter sido.
 */
public record AbvtexSyncStatusDTO(State state, int total, int sealsUpdated, int sealsRemoved,
                                    List<RegisteredCompany> registered, List<FailedCompany> failed) {

    public enum State { IDLE, RUNNING, FINISHED }

    /** Por que uma empresa nova não foi cadastrada, para o usuário decidir se cadastra à mão. */
    public enum FailureReason { MISSING_STREET, INVALID_ZIP_CODE, INVALID_DATA, NOT_FOUND_ON_RECEITA, UNAVAILABLE }

    public record RegisteredCompany(Long customerId, String legalName, String cnpj, String city) {
    }

    public record FailedCompany(String cnpj, String legalName, String city, FailureReason reason) {
    }

    public static AbvtexSyncStatusDTO idle() {
        return new AbvtexSyncStatusDTO(State.IDLE, 0, 0, 0, List.of(), List.of());
    }

    public static AbvtexSyncStatusDTO running(int total, int sealsUpdated, int sealsRemoved) {
        return new AbvtexSyncStatusDTO(State.RUNNING, total, sealsUpdated, sealsRemoved, List.of(), List.of());
    }

    public AbvtexSyncStatusDTO withRegistered(RegisteredCompany company) {
        List<RegisteredCompany> list = new ArrayList<>(registered);
        list.add(company);
        return new AbvtexSyncStatusDTO(state, total, sealsUpdated, sealsRemoved, list, failed);
    }

    public AbvtexSyncStatusDTO withFailed(FailedCompany company) {
        List<FailedCompany> list = new ArrayList<>(failed);
        list.add(company);
        return new AbvtexSyncStatusDTO(state, total, sealsUpdated, sealsRemoved, registered, list);
    }

    public AbvtexSyncStatusDTO finished() {
        return new AbvtexSyncStatusDTO(State.FINISHED, total, sealsUpdated, sealsRemoved, registered, failed);
    }
}
