package com.compressor.inspecoes.components;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToLocalDateConverter implements Converter<String, LocalDate> {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @Override
    public LocalDate convert(String source) {
        if (source == null || source.trim().isEmpty()) {
            return null; // Retorna null para valores nulos ou vazios
        }

        try {
            return LocalDate.parse(source, formatter);
        } catch (Exception e) {
            throw new IllegalArgumentException("Data inválida: " + source);
        }
    }
}

