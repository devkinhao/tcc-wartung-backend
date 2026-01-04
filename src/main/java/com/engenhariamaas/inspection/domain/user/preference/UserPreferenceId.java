package com.engenhariamaas.inspection.domain.user.preference;

import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(of = {"userId", "name"})
public class UserPreferenceId implements Serializable {

    private Long userId;
    private String name;

}

