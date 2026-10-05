package com.engenhariamaas.wartung.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Prefixa os endpoints REST com "/api", liberando o restante das URLs para a SPA (ver
 * {@link SpaWebConfig}). Restrito ao pacote da aplicação para não afetar o springdoc.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String BASE_PACKAGE = "com.engenhariamaas.wartung";

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", HandlerTypePredicate.forBasePackage(BASE_PACKAGE));
    }
}
