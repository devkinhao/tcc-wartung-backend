package com.engenhariamaas.wartung.domain.exceptions;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String message) {
        this(message, null);
    }

    public BusinessException(String message, String code) {
        super(message);
        this.code = code;
    }
}
