package com.engenhariamaas.inspecao.components;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

@Component
public class ThymeleafDateUtils {
    public String formatLocalDate(LocalDate date, String pattern) {
        return date != null ? date.format(DateTimeFormatter.ofPattern(pattern)) : "";
    }
}
